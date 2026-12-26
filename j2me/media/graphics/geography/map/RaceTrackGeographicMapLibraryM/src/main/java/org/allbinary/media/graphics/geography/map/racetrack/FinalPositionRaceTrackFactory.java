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
package org.allbinary.media.graphics.geography.map.racetrack;

import org.allbinary.thread.SynchObject;

public class FinalPositionRaceTrackFactory
{
   private static final SynchObject CLASS_LOCK_OBJECT = new SynchObject();

   public static final int FIRST_POSITION = 1;

   private static int index = FinalPositionRaceTrackFactory.FIRST_POSITION;
      
   private FinalPositionRaceTrackFactory()
   {
   }
   
   public static int getInstance()
   {
      synchronized (FinalPositionRaceTrackFactory.CLASS_LOCK_OBJECT) {
      return FinalPositionRaceTrackFactory.index++;
      }
   }

   public static void reset()
   {
      synchronized (FinalPositionRaceTrackFactory.CLASS_LOCK_OBJECT) {
      FinalPositionRaceTrackFactory.index = FinalPositionRaceTrackFactory.FIRST_POSITION;
      }
   }
}
