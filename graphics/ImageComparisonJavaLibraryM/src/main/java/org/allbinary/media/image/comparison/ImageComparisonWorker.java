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
package org.allbinary.media.image.comparison;

import org.allbinary.util.BasicArrayList;
import org.allbinary.util.BasicArrayListD;

import org.allbinary.input.media.image.capture.CapturedImageWorkerResultsEvent;
import org.allbinary.input.media.image.capture.CapturedImageWorkerResultsListener;
import org.allbinary.logic.StdUtil;
import org.allbinary.logic.communication.log.LogUtil;
import org.allbinary.logic.string.StringMaker;
import org.allbinary.logic.util.event.AllBinaryEventObject;
import org.allbinary.logic.util.event.handler.BasicEventHandler;
import org.allbinary.string.CommonLabels;
import org.allbinary.string.CommonStrings;
import org.allbinary.time.TimeDelayHelper;

public class ImageComparisonWorker
    extends BasicEventHandler
    implements CapturedImageWorkerResultsListener
{
    protected final LogUtil logUtil = LogUtil.getInstance();

    private final CommonStrings commonStrings = CommonStrings.getInstance();
    
    private final BasicArrayList bufferedImageVector = new BasicArrayListD();
    
    private final ImageComparatorConstraintsInterface imageComparatorConstraintsInterface;
    
    private final ImageComparator imageComparator;
    
    private boolean running;
    
    private int index2;
    
    public ImageComparisonWorker(
        final ImageComparatorConstraintsInterface imageComparatorConstraintsInterface)
        throws Exception
    {   
        this.imageComparatorConstraintsInterface =
            imageComparatorConstraintsInterface;
        
        this.imageComparator =new ImageComparator(imageComparatorConstraintsInterface);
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
    
    public void onCaptureEvent(
        final CapturedImageWorkerResultsEvent capturedImageWorkerResultsEvent)
    {
        synchronized (this.lockObject) {
        this.bufferedImageVector.add(capturedImageWorkerResultsEvent);
        
        if(this.bufferedImageVector.size() > 1)
        {
            this.run();
        }
        }
    }
    
    public void onEvent(final AllBinaryEventObject allBinaryEventObject)
    {
        synchronized (this.lockObject) {
        this.onCaptureEvent((CapturedImageWorkerResultsEvent) allBinaryEventObject);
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
            
            if(this.imageComparatorConstraintsInterface.isFrameAllowed(this.index2))
            {
                final CapturedImageWorkerResultsEvent[] capturedImageWorkerResultsEvent =
                    new CapturedImageWorkerResultsEvent[2];
                
                capturedImageWorkerResultsEvent[0] =
                    (CapturedImageWorkerResultsEvent) this.bufferedImageVector.get(0);
                capturedImageWorkerResultsEvent[1] =
                    (CapturedImageWorkerResultsEvent) this.bufferedImageVector.get(1);
                
                if(this.imageComparatorConstraintsInterface.isImageValid(
                    capturedImageWorkerResultsEvent[0].getBufferedImage()) &&
                    this.imageComparatorConstraintsInterface.isImageValid(
                    capturedImageWorkerResultsEvent[1].getBufferedImage()))
                {
                    final ImageComparisonResult imageComparisonResult =
                        this.imageComparator.compare(
                        capturedImageWorkerResultsEvent[0].getBufferedImage(),
                        capturedImageWorkerResultsEvent[1].getBufferedImage(), 
                        capturedImageWorkerResultsEvent[0].getFrame(),
                        capturedImageWorkerResultsEvent[1].getFrame(), 0);
                    
                    final Long frame = capturedImageWorkerResultsEvent[1].getFrame();
                    
                    final ImageComparisonResultFrameCacheable imageComparisonResultFrameCacheable =
                        new ImageComparisonResultFrameCacheable(
                        imageComparisonResult, frame);
                    
                    ImageComparisonResultCacheSingleton.getInstance().add(
                        imageComparisonResultFrameCacheable);
                    
                    this.fireEvent(new ImageComparisonResultsEvent(
                        this, imageComparisonResult));
                    
                    this.logUtil.putF(new StringMaker().append("Image Comparison Result: ").append(imageComparisonResult.toString()).append(" for frame: ").appendlong(frame).toString(), this, this.commonStrings.RUN);
                }
                else
                {
                    this.logUtil.putF(
                        "An Image Was Not Valid: Image Worker Event Processing terminated", this, this.commonStrings.RUN);
                }
            }
            
            //Remove the first frame compared or not
            this.bufferedImageVector.remove(0);
            this.index2++;
            
            final String message = new StringMaker().append("Frame: ").appendint(this.index2).append(CommonLabels.getInstance().ELAPSED).appendlong(timeHelper.getElapsedTNT()).toString();
            this.logUtil.putF(message, this, this.commonStrings.RUN);
            
            this.setRunning(false);
            
            this.logUtil.putF(this.commonStrings.END, this, this.commonStrings.RUN);
        }
        catch (Exception e)
        {
            this.logUtil.put(this.commonStrings.EXCEPTION, this, this.commonStrings.RUN, e);
        }
    }
}
