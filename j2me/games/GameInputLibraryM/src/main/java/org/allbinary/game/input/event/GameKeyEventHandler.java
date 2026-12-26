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
package org.allbinary.game.input.event;


import org.allbinary.logic.communication.log.LogUtil;
import org.allbinary.logic.util.event.EventListenerInterface;
import org.allbinary.string.CommonStrings;
import org.allbinary.thread.SynchObject;


public class GameKeyEventHandler
{
    private final SynchObject lockObject = new SynchObject();

    protected final LogUtil logUtil = LogUtil.getInstance();

    private static final GameKeyEventHandler instance = new GameKeyEventHandler();

    public static GameKeyEventHandler getInstance()
    {
        return GameKeyEventHandler.instance;
    }
    
    private final CommonStrings commonStrings = CommonStrings.getInstance();
    
    private final PressGameKeyEventHandler pressGameKeyEventHandler = 
            PressGameKeyEventHandler.getInstance();
    private final UpGameKeyEventHandler upGameKeyEventHandler = 
            UpGameKeyEventHandler.getInstance();
    private final DownGameKeyEventHandler downGameKeyEventHandler = 
            DownGameKeyEventHandler.getInstance();

    public void removeAllListeners()
    {
        synchronized (this.lockObject) {
        this.pressGameKeyEventHandler.removeAllListeners();
        this.upGameKeyEventHandler.removeAllListeners();
        this.downGameKeyEventHandler.removeAllListeners();
        }
    }

    /*
    public synchronized void addListeners(BasicArrayList vector)
    {
        this.pressGameKeyEventHandler.addListeners(vector);
        this.upGameKeyEventHandler.addListeners(vector);
        this.downGameKeyEventHandler.addListeners(vector);
    }
    */

    //synchronized 
    public void addListenerForPlayer(
            EventListenerInterface eventListenerInterface, int playerInputId)
    {
        this.logUtil.putF(eventListenerInterface.toString(), this, this.commonStrings.ADD_LISTENER);
        //ForcedLogUtil.log(eventListenerInterface.toString(), this);
        
        this.pressGameKeyEventHandler.addListenerSingleThreaded(eventListenerInterface);
        
        this.upGameKeyEventHandler.getInstanceForPlayer(playerInputId).addListenerSingleThreaded(eventListenerInterface);
        this.downGameKeyEventHandler.getInstanceForPlayer(playerInputId).addListenerSingleThreaded(eventListenerInterface);
    }

    public void addListener(
            EventListenerInterface eventListenerInterface)
    {
        this.logUtil.putF(eventListenerInterface.toString(), this, this.commonStrings.ADD_LISTENER);
        //ForcedLogUtil.log(eventListenerInterface.toString(), this);
        
        this.pressGameKeyEventHandler.addListenerSingleThreaded(eventListenerInterface);
        this.upGameKeyEventHandler.addListenerSingleThreaded(eventListenerInterface);
        this.downGameKeyEventHandler.addListenerSingleThreaded(eventListenerInterface);
    }
    
    //synchronized 
    public void removeListener(
            EventListenerInterface eventListenerInterface)
    {
        this.logUtil.putF(eventListenerInterface.toString(), this, this.commonStrings.REMOVE_LISTENER);
        //ForcedLogUtil.log(eventListenerInterface.toString(), this);
        
        this.pressGameKeyEventHandler.removeListenerSingleThreaded(eventListenerInterface);
        this.upGameKeyEventHandler.removeListenerSingleThreaded(eventListenerInterface);
        this.downGameKeyEventHandler.removeListenerSingleThreaded(eventListenerInterface);
        
        //this.logUtil.putF(this.commonStrings.END, this, this.commonStrings.REMOVE_LISTENER);
    }
}
