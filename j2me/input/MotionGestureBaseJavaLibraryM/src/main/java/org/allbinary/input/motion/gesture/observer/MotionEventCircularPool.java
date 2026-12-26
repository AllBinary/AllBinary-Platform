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
package org.allbinary.input.motion.gesture.observer;

import org.allbinary.game.input.InputFactory;
import org.allbinary.input.motion.gesture.MotionGestureInput;
import org.allbinary.input.motion.gesture.TouchMotionGestureFactory;
import org.allbinary.logic.util.event.AllBinaryEventCircularPool;
import org.allbinary.thread.SynchObject;

public class MotionEventCircularPool {
    private final SynchObject lockObject = new SynchObject();

    public static MotionEventCircularPool createPool(int id)
    {
        return new MotionEventCircularPool(id);
    }
    
    private final int MIN = TouchMotionGestureFactory.getInstance().LAST_MOTION.getId();
    
    private AllBinaryEventCircularPool eventPool = 
        new AllBinaryEventCircularPool((InputFactory.getInstance().MAX - 1) - this.MIN);

    private MotionEventCircularPool(int id)
    {
        this.eventPool.initAllBinaryEventCircularPool(new MotionEventFactory(this.eventPool, id));
    }
    
    public MotionGestureEvent getInstance(MotionGestureInput motionGestureInput)
          throws Exception
    {
        synchronized (this.lockObject) {
        return (MotionGestureEvent) this.eventPool.getInstance(motionGestureInput.getId() - this.MIN);
        }
    }
}
