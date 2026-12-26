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
package org.allbinary.animation;

import org.allbinary.logic.util.event.handler.BasicEventHandler;
import org.allbinary.thread.SynchObject;

/**
 *
 * @author user
 */
public class AnimationEventHandler extends BasicEventHandler
{
   private static final SynchObject CLASS_LOCK_OBJECT = new SynchObject();

   private static final AnimationEventHandler eventHandler = new AnimationEventHandler();

   private AnimationEventHandler()
   {
   }

   public static AnimationEventHandler getInstance()
   {
      synchronized (AnimationEventHandler.CLASS_LOCK_OBJECT) {
      return AnimationEventHandler.eventHandler;
      }
   }
}
