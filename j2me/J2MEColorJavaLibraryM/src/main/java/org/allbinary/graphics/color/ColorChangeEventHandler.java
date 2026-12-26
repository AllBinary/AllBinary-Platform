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
package org.allbinary.graphics.color;

import org.allbinary.logic.util.event.handler.BasicEventHandler;

public class ColorChangeEventHandler extends BasicEventHandler
{
   private static final Object CLASS_LOCK_OBJECT = new Object();

   private static final ColorChangeEventHandler eventHandler = 
      new ColorChangeEventHandler();

   private ColorChangeEventHandler()
   {
   }

   public static ColorChangeEventHandler getInstance()
   {
      synchronized (ColorChangeEventHandler.CLASS_LOCK_OBJECT) {
      return ColorChangeEventHandler.eventHandler;
      }
   }
}
