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
package org.allbinary.media.audio;

import javax.microedition.media.Control;
import javax.microedition.media.MediaException;
import javax.microedition.media.Player;
import javax.microedition.media.PlayerListener;

import org.allbinary.logic.string.StringUtil;
import org.allbinary.string.CommonStrings;
import org.allbinary.util.BasicArrayList;
import org.allbinary.util.BasicArrayListD;

//BasicPlayerJavaLibrary
public class BasicPlayer implements Player, Controllable2
{
   protected final Object lockObject = new Object();

   protected final CommonStrings commonStrings = CommonStrings.getInstance();

   public static String CONTROL_TYPE = "ToneControl";
   
   protected final BasicArrayList listenersList = new BasicArrayListD();
   
   //private TimeBase timeBase;
   
   protected int stateP;

   protected int loopCountP;
   
   public BasicPlayer()
   {
      this.setLoopCount(0);
      this.setState(Player.UNREALIZED);
   }

   @Override
   public String getContentType()
   {
       return StringUtil.getInstance().EMPTY_STRING;
   }

   @Override
   public Control getControl(String controlType)
   {
       return new NullControl();
   }

   @Override
   public Control[] getControls()
   {
       return new Control[0];
   }

   @Override
   public void close()
   {
   }
   
   @Override
   public void addPlayerListener(PlayerListener playerListener)
   {
      synchronized (this.lockObject) {
      if(!this.listenersList.contains(playerListener)) {
          this.listenersList.add(playerListener);
      }
      }
   }

   @Override
   public void removePlayerListener(PlayerListener playerListener)
   {
       this.listenersList.remove(playerListener);
   }

   @Override
   public int getState()
   {
      return this.stateP;
   }

   public void setState(int state)
   {
      synchronized (this.lockObject) {
      this.stateP = state;
      }
   }

   @Override
   public long getDuration()
   {
      return 0;
   }
   
   @Override
   public long getMediaTime()
   {
      return 0;
   }
   
   /*
   public TimeBase getTimeBase()
   {
      return this.timeBase;
   }
   
   public synchronized void setTimeBase(TimeBase timeBase)
   {
      this.timeBase = timeBase;
   }
   */
   
   @Override
   public void deallocate()
   {
   }
   
   @Override
   public void prefetch() throws MediaException
   {
   }
   
   @Override
   public void realize() throws MediaException
   {
   }

   @Override
   public void setLoopCount(int count)
   {
      synchronized (this.lockObject) {
      this.loopCountP = count;
      }
   }

   protected int getLoopCount()
   {
      return this.loopCountP;
   }

   @Override
   public long setMediaTime(long now) throws MediaException
   {
      synchronized (this.lockObject) {
      return 0;
      }
   }
   
   @Override
   public void start() throws MediaException
   {
      synchronized (this.lockObject) {
      this.setState(Player.STARTED);
      }
   }
   
   @Override
   public void stop() throws MediaException
   {
      synchronized (this.lockObject) {
      this.setState(Player.PREFETCHED);
      }
   }
   
   @Override
   public void setVolume(final int leftVolume, final int rightVolume) {
       
   }
}
