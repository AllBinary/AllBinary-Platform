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
package org.allbinary.game.displayable.canvas;

import javax.microedition.lcdui.CommandListener;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.NullCommandListener;

import org.allbinary.game.init.BasicBuildGameInitializerFactory;
import org.allbinary.game.layer.AllBinaryGameLayerManager;
import org.allbinary.game.score.NoHighScoresFactory;
import org.allbinary.logic.NullUtil;
import org.allbinary.logic.communication.log.LogUtil;
import org.allbinary.string.CommonStrings;

public class NullGameCanvas extends AllBinaryGameCanvas
{
    private static NullGameCanvas createNull() {
        try {
            return new NullGameCanvas(AllBinaryGameLayerManager.getNullInstance());
        } catch (Exception e) {
            LogUtil.getInstance().put(CommonStrings.getInstance().EXCEPTION, "NullGameCanvas", CommonStrings.getInstance().GET_INSTANCE, e);
            throw new RuntimeException();
        }
    }

    private static Object instance = NullUtil.getInstance().NULL_OBJECT;
    
    public static NullGameCanvas getInstance()
    {
        if(NullGameCanvas.instance == NullUtil.getInstance().NULL_OBJECT) {
           NullGameCanvas.instance = NullGameCanvas.createNull();
        }

        return (NullGameCanvas) NullGameCanvas.instance;
    }

    public static NullGameCanvas createCanvas(
            final AllBinaryGameLayerManager gameLayerManager) throws Exception
    {
        final NullGameCanvas nullGameCanvas = new NullGameCanvas(gameLayerManager);
        
        nullGameCanvas.setInitialized(true);
        nullGameCanvas.setTitle(NullGameCanvas.NO_GAME);

        return nullGameCanvas;
    }
    
    public static final String NO_GAME = "No Background Game";
    
    protected NullGameCanvas(final AllBinaryGameLayerManager gameLayerManager) throws Exception
    {
        super(NullCommandListener.NULL_COMMAND_LISTENER,
                gameLayerManager,
                NoHighScoresFactory.getInstance(),
                BasicBuildGameInitializerFactory.NULL_BASE_BUILD_GMAE_INITIALIZER_FACTORY
                , false
        );

        super.setWait(1200);
    }

    @Override
    public boolean isGameOver()
    {
        synchronized (this.lockObject) {
        return false;
        }
    }

    private boolean runningNull = true;
    @Override
    public void setRunning(boolean running)
    {
        this.runningNull = running;
    }

    @Override
    public boolean isRunning()
    {
        synchronized (this.lockObject) {
        return this.runningNull;
        }
    }
    
    @Override
    public void pause()
    {
        synchronized (this.lockObject) {
        this.setPaused(true);
        }
    }

    @Override
    public void unPause()
    {
        synchronized (this.lockObject) {
        this.setPaused(false);
        }
    }

    @Override
    public void initCommands(final CommandListener cmdListener)
    {
        this.removeAllCommands();
        
        // this.addCommand(GameCommands.QUIT_COMMAND);
        // this.addCommand(GameCommands.RESTART_COMMAND);

        this.setCommandListener(cmdListener);
    }

    @Override
    public void buildGameInit(final boolean isProgress) throws Exception
    {
        //this.getLayerManager().cleanup();

        //this.getLayerManager().append(new PlayerGameInputGameLayer());
    }

    @Override
    public void draw(final Graphics graphics)
    {
        //this.clear(graphics);

        //this.paintableInterface.paint(graphics);
        
    }

    @Override
    public void run()
    {
        try
        {
            this.logUtil.putF(this.commonStrings.START_RUNNABLE, this, this.commonStrings.RUN);

            //this.setRunning(false);

            this.logUtil.putF(this.commonStrings.END_RUNNABLE, this, this.commonStrings.RUN);
        }
        catch (Exception e)
        {
            this.logUtil.put(this.commonStrings.EXCEPTION, this, this.commonStrings.RUN, e);
        }
    }
    
    public static final int TYPE = 1;
    @Override
    public int getType() {
        return NullGameCanvas.TYPE;
    }
    
}