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
package org.allbinary.input.motion.button;

import org.allbinary.game.input.InputFactory;
import org.allbinary.game.input.mapping.InputToGameKeyMapping;
import org.allbinary.logic.NullUtil;
import org.allbinary.logic.communication.log.LogUtil;
import org.allbinary.logic.string.StringMaker;
import org.allbinary.string.CommonLabels;
import org.allbinary.thread.SynchObject;
import org.allbinary.util.BasicArrayList;
import org.allbinary.util.BasicArrayListD;

public class BasicTouchInputFactory
        //extends BaseTouchInputFactory
{
    private final SynchObject lockObject = new SynchObject();

    private static Object instance = NullUtil.getInstance().NULL_OBJECT;

    public static BasicTouchInputFactory getInstance()
    {
        if(BasicTouchInputFactory.instance == NullUtil.getInstance().NULL_OBJECT) {
            BasicTouchInputFactory.instance = new BasicTouchInputFactory();
        }
        
        return (BasicTouchInputFactory) BasicTouchInputFactory.instance;
    }
    
    protected final LogUtil logUtil = LogUtil.getInstance();
    
    public final TouchButtonInput SPECIAL_BUTTON_SIX =
        new TouchButtonInput(InputFactory.getInstance().MAX - 30, "Button 6");
    
    public final TouchButtonInput SPECIAL_BUTTON_FIVE =
        new TouchButtonInput(InputFactory.getInstance().MAX - 31, "Button 5");

    public final TouchButtonInput SPECIAL_BUTTON_FOUR =
       new TouchButtonInput(InputFactory.getInstance().MAX - 32, "Button 4");
    public final TouchButtonInput SPECIAL_BUTTON_THREE =
       new TouchButtonInput(InputFactory.getInstance().MAX - 33, "Button 3");
    
    public final TouchButtonInput SPECIAL_BUTTON_TWO =
       new TouchButtonInput(InputFactory.getInstance().MAX - 34, "Button 2");
    public final TouchButtonInput SPECIAL_BUTTON_ONE =
       new TouchButtonInput(InputFactory.getInstance().MAX - 35, "Button 1");

    public final TouchButtonInput UP = new TouchButtonInput(InputFactory.getInstance().MAX - 36, "Up Button");
    public final TouchButtonInput LEFT = new TouchButtonInput(InputFactory.getInstance().MAX - 37, "Left Button");
    public final TouchButtonInput RIGHT = new TouchButtonInput(InputFactory.getInstance().MAX - 38, "Right Button");
    public final TouchButtonInput DOWN = new TouchButtonInput(InputFactory.getInstance().MAX - 39, "Down Button");

    public final TouchButtonInput NONE = new TouchButtonInput(InputFactory.getInstance().MAX - 40, "No Button");

    private boolean initialized = false;
    
    private final BasicArrayList list = new BasicArrayListD();
    public void init(InputToGameKeyMapping inputToGameKeyMapping)
    {
        synchronized (this.lockObject) {
        if (!this.initialized)
        {
            this.initialized = true;
            
            this.list.add(this.UP);
            this.list.add(this.LEFT);
            this.list.add(this.RIGHT);
            this.list.add(this.DOWN);
            this.list.add(SPECIAL_BUTTON_TWO);
            this.list.add(SPECIAL_BUTTON_FOUR);
            this.list.add(SPECIAL_BUTTON_THREE);
            this.list.add(SPECIAL_BUTTON_ONE);
            this.list.add(SPECIAL_BUTTON_FIVE);
            this.list.add(SPECIAL_BUTTON_SIX);
            this.updateAllList(this.list, inputToGameKeyMapping);
        }
        }
    }

    public void updateAll(InputToGameKeyMapping inputToGameKeyMapping)
    {
        this.updateAllList(this.getList(), inputToGameKeyMapping);
    }
    
    public void updateAllList(BasicArrayList list, InputToGameKeyMapping inputToGameKeyMapping)
    {
        this.logUtil.putF(new StringMaker().append(CommonLabels.getInstance().START).appendint(list.size()).toString(), this, "updateAll");

        for (int index = list.size() - 1; index >= 0; index--)
        {
            TouchButtonInput touchButtonInput = 
                (TouchButtonInput) list.get(index);
            touchButtonInput.update(inputToGameKeyMapping);
        }
    }
    
    public BasicArrayList getList()
    {
        return this.list;
    }
}
