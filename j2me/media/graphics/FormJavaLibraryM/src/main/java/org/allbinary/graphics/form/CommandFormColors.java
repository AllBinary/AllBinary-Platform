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
package org.allbinary.graphics.form;

import org.allbinary.graphics.color.BasicColor;
import org.allbinary.graphics.color.BasicColorFactory;

/**
 * The colors a game chooses for its command menus. Without them the menu has the colors of the scene.
 */
public class CommandFormColors
{
    private static final CommandFormColors instance = new CommandFormColors();

    /**
     * @return the instance
     */
    public static CommandFormColors getInstance()
    {
        return CommandFormColors.instance;
    }

    private BasicColor textBasicColor = BasicColorFactory.getInstance().NULL_COLOR;
    private BasicColor buttonBasicColor = BasicColorFactory.getInstance().NULL_COLOR;
    private BasicColor selectedButtonBasicColor = BasicColorFactory.getInstance().NULL_COLOR;

    private CommandFormColors()
    {
    }

    public void set(final BasicColor textBasicColor, final BasicColor buttonBasicColor, final BasicColor selectedButtonBasicColor)
    {
        this.textBasicColor = textBasicColor;
        this.buttonBasicColor = buttonBasicColor;
        this.selectedButtonBasicColor = selectedButtonBasicColor;
    }

    public boolean isSet()
    {
        return this.textBasicColor != BasicColorFactory.getInstance().NULL_COLOR;
    }

    public BasicColor getTextBasicColor()
    {
        return this.textBasicColor;
    }

    public BasicColor getButtonBasicColor()
    {
        return this.buttonBasicColor;
    }

    public BasicColor getSelectedButtonBasicColor()
    {
        return this.selectedButtonBasicColor;
    }
}
