/*
* AllBinary Open License Version 1
* Copyright (c) 2011 AllBinary
* 
* By agreeing to this license you and any business entity you represent are
* legally bound to the AllBinary Open License Version 1 legal agreement.
* 
* You may obtain the AllBinary Open License Version 1 legal agreement from
* AllBinary or the root directory of AllBinary's AllBinary Platform repository.
* 
* Created By: Travis Berthelot
* 
*/
package org.allbinary.media.image.search;

import java.awt.image.BufferedImage;
import org.allbinary.util.BasicArrayList;
import org.allbinary.util.BasicArrayListD;
import org.allbinary.logic.StdUtil;

import org.allbinary.logic.communication.log.LogUtil;
import org.allbinary.logic.util.event.AllBinaryEventObject;
import org.allbinary.logic.util.event.handler.BasicEventHandler;
import org.allbinary.media.image.comparison.ImageComparisonResult;
import org.allbinary.media.image.comparison.ImageComparisonResultsEvent;
import org.allbinary.media.image.comparison.ImageComparisonResultsListener;
import org.allbinary.string.CommonLabels;
import org.allbinary.string.CommonStrings;
import org.allbinary.time.TimeDelayHelper;

public class ImageComparisonSearchWorker
    extends BasicEventHandler
    implements ImageComparisonResultsListener
{
    protected final LogUtil logUtil = LogUtil.getInstance();

    protected final CommonStrings commonStrings = CommonStrings.getInstance();
    
    private final BasicArrayList imageComparisonInfoVector;
    
    private long index;
    
    private boolean running;
    
    private ImageComparisonSearchConstraintsInterface imageSearchConstraintsInterface;

    public ImageComparisonSearchWorker(
        ImageComparisonSearchConstraintsInterface imageSearchConstraintsInterface)
    {
        this.imageComparisonInfoVector = new BasicArrayListD();
        
        this.imageSearchConstraintsInterface =
            imageSearchConstraintsInterface;
    }
    
    public void onImageComparisonResultsEvent(
        ImageComparisonResultsEvent imageComparisonResultsEvent)
    {
        this.imageComparisonInfoVector.add(
            imageComparisonResultsEvent.getImageComparisonResult());
        
        this.run();
    }
    
    public void onEvent(AllBinaryEventObject allBinaryEventObject)
    {
        this.onImageComparisonResultsEvent(
            (ImageComparisonResultsEvent) allBinaryEventObject);
    }
    
    public boolean isRunning()
    {
        synchronized (this.lockObject) {
        return this.running;
        }
    }
    
    public void setRunning(boolean running)
    {
        synchronized (this.lockObject) {
        this.running = running;
        }
    }
        
    public void run()
    {
        try
        {
            this.logUtil.putF(this.commonStrings.START, this, this.commonStrings.RUN);
            
            this.setRunning(true);
            
            TimeDelayHelper timeHelper = new TimeDelayHelper(1000);
            
            timeHelper.setStartTimeTNT();
            
            ImageComparisonResult imageComparisonInfo =
                (ImageComparisonResult) this.imageComparisonInfoVector.get(0);
            
            this.logUtil.putF(imageComparisonInfo.toString(), this, this.commonStrings.RUN);
            
            BufferedImage latestBufferedImage =
                imageComparisonInfo.getBufferedImages()[1];
            
            /*
            ImageSearch imageSearch =
                new ImageSearch(
                    this.imageSearchConstraintsInterface,
                    imageComparisonInfo);
            */
            
            //this.fireEvent(new ImageComparisonSearchResultsEvent(this, imageSearch));
            
            this.imageComparisonInfoVector.remove(imageComparisonInfo);
            
            this.index++;
            
            this.logUtil.putF(
                CommonLabels.getInstance().ELAPSED + timeHelper.getElapsedTNT(), this, this.commonStrings.RUN);
            
            this.setRunning(false);
            
            this.logUtil.putF(this.commonStrings.END, this, this.commonStrings.RUN);
        }
        catch (Exception e)
        {
            this.logUtil.put(this.commonStrings.EXCEPTION, this, this.commonStrings.RUN, e);
        }
    }
}