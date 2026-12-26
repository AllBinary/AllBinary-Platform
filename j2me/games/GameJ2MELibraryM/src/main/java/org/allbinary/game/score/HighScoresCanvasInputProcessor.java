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
package org.allbinary.game.score;


import javax.microedition.lcdui.Graphics;

import org.allbinary.game.input.PlayerGameInput;
import org.allbinary.game.input.event.GameKeyEvent;
import org.allbinary.game.score.displayable.HighScoresCanvas;
import org.allbinary.util.BasicArrayList;
import org.allbinary.util.BasicArrayListD;


public class HighScoresCanvasInputProcessor extends PlayerGameInput
{
    private final HighScoresCanvas highScoresCanvas;
    
    public HighScoresCanvasInputProcessor(HighScoresCanvas highScoresCanvas)
    {
        super(new BasicArrayListD(), new BasicArrayListD(), -1);

        this.highScoresCanvas = highScoresCanvas;
    }

    public void open()
    {
        
    }
    
    public void close()
    {
        
    }
    
    @Override
    public void onPressGameKeyEvent(GameKeyEvent gameKeyEvent)
    {
        synchronized (this.lockObject) {
        super.onPressGameKeyEvent(gameKeyEvent);
        
        this.update();
        }
    }
    
    @Override
    public void onDownGameKeyEvent(GameKeyEvent gameKeyEvent)
    {
        synchronized (this.lockObject) {
        super.onDownGameKeyEvent(gameKeyEvent);
        
        this.update();
        }
    }

    @Override
    public void onUpGameKeyEvent(GameKeyEvent gameKeyEvent)
    {
        synchronized (this.lockObject) {
        super.onUpGameKeyEvent(gameKeyEvent);
        
        this.update();
        }
    }
    
    public void paint(Graphics graphics)
    {
        
    }

    public HighScoresCanvas getHighScoresCanvas()
    {
        return this.highScoresCanvas;
    }
}
