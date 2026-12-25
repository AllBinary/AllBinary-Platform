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
package org.allbinary.canvas;


import org.allbinary.logic.communication.log.PreLogUtil;
import org.allbinary.logic.math.PrimitiveLongSingleton;
import org.allbinary.logic.math.ScaleFactorFactory;
import org.allbinary.logic.string.StringMaker;
import org.allbinary.logic.string.StringUtil;
import org.allbinary.string.CommonSeps;
import org.allbinary.time.GameTickTimeDelayHelper;
import org.allbinary.time.GameTickTimeDelayHelperFactory;
import org.allbinary.time.TimeDelayHelper;


public class BaseGameStatistics
{
    //protected final LogUtil logUtil = LogUtil.getInstance();

    private final TimeDelayHelper timeDelayHelper = new TimeDelayHelper(Integer.MAX_VALUE);
    private final TimeDelayHelper updateDelayHelper = new TimeDelayHelper(2000);

    private long totalRefreshes;
    private long totalFrames;

    protected final GameTickTimeDelayHelper gameTickTimeDelayHelper = GameTickTimeDelayHelperFactory.getInstance();

    // private PrimitiveLongUtil primitiveLongUtil;

    public BaseGameStatistics()
    {
        /*
         * try { this.primitiveLongUtil = new PrimitiveLongUtil(1000000000); }
         * catch(Exception e) { this.logUtil.putF(this.commonStrings.EXCEPTION, * this, this.commonStrings.CONSTRUCTOR); }
         */
    }

    public void init()
    {
        this.timeDelayHelper.setStartTimeTNT();
        this.totalRefreshes = 0;
        this.totalFrames = 0;
    }

    public void add(String string) {
        
    }
        
    // never really implemented
    public void process()
    {
        // this.logUtil.putF(this.commonStrings.START, "Refresh", commonStrings.PROCESS);
        // if (timeDelayHelper.isTime())
        // {

        // }
    }

    public void nextFrame()
    {
        this.totalFrames++;
    }

    //Testing only (not committed): paint timing printed every PAINT_REPORT_MS for GameFrameRateProbe.
    // private final long PAINT_REPORT_MS = 5000;
    // private final long PAINT_GAP_MS = 100;
    // private final String PAINT_STATS = "PaintStatistics";
    // private final String NEXT_REFRESH = "nextRefresh";
    // private final String PAINT_PAINTS = "paint_stats paints ";
    // private final String PAINT_FRAMES = " frames ";
    // private final String PAINT_MS = " ms ";
    // private final String PAINT_MAX_GAP = " max_gap_ms ";
    // private final String PAINT_OVER = " gaps_over_100ms ";
    // private final String PAINT_TOTAL = " total_paints ";
    // private long paintReportStartTime;
    // private long lastPaintTime;
    // private long paintReportPaints;
    // private long paintReportFrames;
    // private long paintReportMaxGap;
    // private long paintReportOverGaps;
    // private long paintTotal;

    public void nextRefresh()
    {
        this.totalRefreshes++;

        // final long currentTime = System.currentTimeMillis();
        // if (this.paintReportStartTime == 0)
        // {
        //     this.paintReportStartTime = currentTime;
        //     this.lastPaintTime = currentTime;
        //     this.paintReportFrames = this.totalFrames;
        // }

        // final long gap = currentTime - this.lastPaintTime;
        // if (gap > this.paintReportMaxGap)
        // {
        //     this.paintReportMaxGap = gap;
        // }
        // if (gap > this.PAINT_GAP_MS)
        // {
        //     this.paintReportOverGaps++;
        // }
        // this.lastPaintTime = currentTime;
        // this.paintReportPaints++;
        // this.paintTotal++;

        // final long elapsed = currentTime - this.paintReportStartTime;
        // if (elapsed >= this.PAINT_REPORT_MS)
        // {
        //     final StringMaker stringMaker = new StringMaker();
        //     stringMaker.append(this.PAINT_PAINTS);
        //     stringMaker.appendlong(this.paintReportPaints);
        //     stringMaker.append(this.PAINT_FRAMES);
        //     stringMaker.appendlong(this.totalFrames - this.paintReportFrames);
        //     stringMaker.append(this.PAINT_MS);
        //     stringMaker.appendlong(elapsed);
        //     stringMaker.append(this.PAINT_MAX_GAP);
        //     stringMaker.appendlong(this.paintReportMaxGap);
        //     stringMaker.append(this.PAINT_OVER);
        //     stringMaker.appendlong(this.paintReportOverGaps);
        //     stringMaker.append(this.PAINT_TOTAL);
        //     stringMaker.appendlong(this.paintTotal);
        //     PreLogUtil.put(stringMaker.toString(), this.PAINT_STATS, this.NEXT_REFRESH);

        //     this.paintReportStartTime = currentTime;
        //     this.paintReportPaints = 0;
        //     this.paintReportFrames = this.totalFrames;
        //     this.paintReportMaxGap = 0;
        //     this.paintReportOverGaps = 0;
        // }
    }

    private final int DEFAULT_SCALE_FACTOR = 
            ScaleFactorFactory.getInstance().DEFAULT_SCALE_FACTOR;
    
    public short getRefreshRate()
    {
        long elapsed = this.timeDelayHelper.getElapsed(this.gameTickTimeDelayHelper.startTime);
        
        if(elapsed > 1)
        {
            final short time = (short) (this.totalRefreshes / (elapsed >> this.DEFAULT_SCALE_FACTOR));
            return time;
        }
        else
        {
            return 0;
        }
    }
    
    // Helper method for deciding if I should buffer
    /*
     * public static boolean shouldBuffer() { if ((totalRefreshes / 10 * 9) <
     * totalFrames) { return false; } else { return true; } }
     */

    protected TimeDelayHelper getTimeDelayHelper()
    {
        return this.timeDelayHelper;
    }

    protected final String NOT = "Not enough Time to Calculate";
    
    private final String EMPTY_STRING = StringUtil.getInstance().EMPTY_STRING;
    private final String[] STRING_ARRAY =
    { " Total Time: ", this.EMPTY_STRING, " Total Frames: ", this.EMPTY_STRING,
            " Frames/10 Sec: ", this.EMPTY_STRING, " Total Paints: ",
            this.EMPTY_STRING, " Paints/10 Sec: ", this.EMPTY_STRING };

    private final char SPACE_CHAR = ' ';
    private final char PLUS_CHAR = '+';
    private final char X_CHAR = 'X';

    private final char[][] CHAR_ARRAY =
    {
    { 'F', 'r', 'a', 'm', 'e', 's', '/', '1', '0', ' ', 'S', 'e', 'c', ':' },
    { 'X', 'X' },
    { 'P', 'a', 'i', 'n', 't', 's', '/', '1', '0', ' ', 'S', 'e', 'c', ':' },
    { 'X', 'X' } };

    private final PrimitiveLongSingleton primitiveLongSingleton = PrimitiveLongSingleton.getInstance();
    
    public char[][] to2DCharArray()
    {
        long totalTime = this.timeDelayHelper.getElapsed(this.gameTickTimeDelayHelper.startTime);
        totalTime = (totalTime >> this.DEFAULT_SCALE_FACTOR);

        if (totalTime > 0 && this.updateDelayHelper.isTime(this.gameTickTimeDelayHelper.startTime))
        {
            int framesPerSec = (int) (this.totalFrames / totalTime);

            if (framesPerSec < 10)
            {
                this.CHAR_ARRAY[1][0] = this.SPACE_CHAR;
                this.CHAR_ARRAY[1][1] = this.primitiveLongSingleton.NUMBER_CHAR_ARRAY[framesPerSec];
            } else if (framesPerSec < 100)
            {
                int tens = framesPerSec / 10;
                int removeTens = tens * 10;
                this.CHAR_ARRAY[1][0] = this.primitiveLongSingleton.NUMBER_CHAR_ARRAY[tens];
                this.CHAR_ARRAY[1][1] = this.primitiveLongSingleton.NUMBER_CHAR_ARRAY[framesPerSec - removeTens];                
            } else
            {
                this.CHAR_ARRAY[1][0] = this.PLUS_CHAR;
                this.CHAR_ARRAY[1][1] = this.PLUS_CHAR;
            }

            int refreshesPerSec = (int) (this.totalRefreshes / totalTime);

            if (refreshesPerSec < 10)
            {
                this.CHAR_ARRAY[3][0] = this.X_CHAR;
                this.CHAR_ARRAY[3][1] = this.primitiveLongSingleton.NUMBER_CHAR_ARRAY[refreshesPerSec];
            } else if (refreshesPerSec < 100)
            {
                int tens = refreshesPerSec / 10;
                int removeTens = tens * 10;
                this.CHAR_ARRAY[3][0] = this.primitiveLongSingleton.NUMBER_CHAR_ARRAY[refreshesPerSec / 10];
                this.CHAR_ARRAY[3][1] = this.primitiveLongSingleton.NUMBER_CHAR_ARRAY[refreshesPerSec - removeTens];
            } else
            {
                this.CHAR_ARRAY[3][0] = this.PLUS_CHAR;
                this.CHAR_ARRAY[3][1] = this.PLUS_CHAR;
            }
        }
        return this.CHAR_ARRAY;
    }

    public String[] toStringArray()
    {
        long totalTime = this.timeDelayHelper.getElapsed(this.gameTickTimeDelayHelper.startTime);
        totalTime = (totalTime / 10000);

        if (totalTime > 0)
        {
            this.STRING_ARRAY[1] = Long.toString(totalTime);
            this.STRING_ARRAY[3] = Long.toString(this.totalFrames);
            this.STRING_ARRAY[5] = Long.toString(this.totalFrames / totalTime);
            this.STRING_ARRAY[7] = Long.toString(this.totalRefreshes);
            this.STRING_ARRAY[9] = Long.toString(this.totalRefreshes / totalTime);
        } else
        {
            String string = this.EMPTY_STRING;
            this.STRING_ARRAY[1] = string;
            this.STRING_ARRAY[3] = string;
            this.STRING_ARRAY[5] = string;
            this.STRING_ARRAY[7] = string;
            this.STRING_ARRAY[9] = string;
        }

        return this.STRING_ARRAY;
    }

    public String toStringAt(long totalTime)
    {
        StringMaker stringBuffer = new StringMaker();

        stringBuffer.append(this.STRING_ARRAY[0]);
        stringBuffer.appendlong(totalTime);
        stringBuffer.append(this.STRING_ARRAY[2]);
        stringBuffer.appendlong(this.totalFrames);
        stringBuffer.append(this.STRING_ARRAY[4]);
        stringBuffer.appendlong(this.totalFrames / totalTime);
        
        if(this.totalRefreshes > 0)
        {
            stringBuffer.append(this.STRING_ARRAY[6]);
            stringBuffer.appendlong(this.totalRefreshes);
            stringBuffer.append(this.STRING_ARRAY[8]);
            stringBuffer.appendlong(this.totalRefreshes / totalTime);
            stringBuffer.append(CommonSeps.getInstance().NEW_LINE);
        }

        return stringBuffer.toString();
    }
    
    public String toString()
    {
        long totalTime = this.timeDelayHelper.getElapsed(this.gameTickTimeDelayHelper.startTime);
        totalTime = (totalTime / 1000);

        if (totalTime > 0)
        {
        	return this.toStringAt(totalTime);
        } else
        {
            return this.NOT;
        }
    }
}
