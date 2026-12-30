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

import org.allbinary.logic.string.StringMaker;

//J2SE
//ActualPlatform
public class GameStatisticsFactory extends BaseGameStatistics
{
    private static final GameStatisticsFactory instance = new GameStatisticsFactory();

    //ActualPlatform
    public static GameStatisticsFactory getInstance()
    {
        return GameStatisticsFactory.instance;
    }
    
    private final StringMaker stringBuffer = new StringMaker();
    private final Object lockObject = new Object();
    
    @Override
    //ActualPlatform
    public void add(final String string)
    {
        synchronized (this.lockObject)
        {
            if(this.stringBuffer.length() > 12000)
            {
                this.stringBuffer.delete(0, this.stringBuffer.length());
                this.stringBuffer.append("Old Stats Cleared");
            }
            this.stringBuffer.append(string);
        }
    }
    
    //ActualPlatform
    public String toString()
    {
        synchronized (this.lockObject)
        {
            return new StringMaker().append(super.toString()).append(this.stringBuffer.toString()).toString();
        }
    }
}
