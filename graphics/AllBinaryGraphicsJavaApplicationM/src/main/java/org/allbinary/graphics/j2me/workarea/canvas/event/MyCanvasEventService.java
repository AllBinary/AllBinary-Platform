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
package org.allbinary.graphics.j2me.workarea.canvas.event;

import java.util.EventListener;
import javax.swing.event.EventListenerList;
import org.allbinary.thread.SynchObject;

public class MyCanvasEventService
{
   private static final SynchObject CLASS_LOCK_OBJECT = new SynchObject();

   private static EventListenerList listenerList =
            new EventListenerList();
      
   public static String DELETE = "delete";
   public static String DUPLICATE = "duplicate";
   public static String SELECT = "select";
   public static String ROTATE = "rotate";
   public static String EXPLODE = "explode";
   public static String AUTOEXPLODE = "autoExplode";
   public static String CENTER = "center";
   
   //private static String CUT = "cut";
   //private static String PASTE = "paste";

   private MyCanvasEventService()
   {      
   }
    
   public static void addListener(MyCanvasEventListener listener) 
   {      
      synchronized (MyCanvasEventService.CLASS_LOCK_OBJECT) {
      MyCanvasEventService.listenerList.add((Class<EventListener>) (Class<?>) listener.getClass(), (EventListener) listener);
      }
   }

   public static void removeListener(MyCanvasEventListener listener) 
   {    
      synchronized (MyCanvasEventService.CLASS_LOCK_OBJECT) {
      MyCanvasEventService.listenerList.remove((Class<EventListener>) (Class<?>) listener.getClass(), (EventListener) listener);
      }
   }
       
   public static void fire(MyCanvasEvent evt) 
           throws Exception
   {
      synchronized (MyCanvasEventService.CLASS_LOCK_OBJECT) {
      Object[] listeners = listenerList.getListenerList();
      
      for (int i=0; i<listeners.length; i+=2) 
      {         
         if (listeners[i]==listeners[i+1].getClass()) 
         {
            if(evt.getCommand().compareTo(MyCanvasEventService.DELETE)==0)
            {
               ((MyCanvasEventListener)listeners[i+1]).delete(evt);
            }
            else
            if(evt.getCommand().compareTo(MyCanvasEventService.DUPLICATE)==0)
            {
               ((MyCanvasEventListener)listeners[i+1]).duplicate(evt);
            }
            else
            if(evt.getCommand().compareTo(MyCanvasEventService.SELECT)==0)
            {
               ((MyCanvasEventListener)listeners[i+1]).select(evt);
            }
            else
            if(evt.getCommand().compareTo(MyCanvasEventService.ROTATE)==0)
            {
               ((MyCanvasEventListener)listeners[i+1]).rotate(evt);
            }
            else
            if(evt.getCommand().compareTo(MyCanvasEventService.EXPLODE)==0)
            {
               ((MyCanvasEventListener)listeners[i+1]).explode(evt);
            }
            else
            if(evt.getCommand().compareTo(MyCanvasEventService.AUTOEXPLODE)==0)
            {
               ((MyCanvasEventListener)listeners[i+1]).autoExplode(evt);
            }
            else
            if(evt.getCommand().compareTo(MyCanvasEventService.CENTER)==0)
            {
               ((MyCanvasEventListener)listeners[i+1]).center(evt);
            }
         }
      }
      }
   }   
}
