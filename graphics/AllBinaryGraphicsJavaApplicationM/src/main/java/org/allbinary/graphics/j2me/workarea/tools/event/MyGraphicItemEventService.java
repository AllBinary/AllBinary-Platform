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
package org.allbinary.graphics.j2me.workarea.tools.event;

import java.util.EventListener;
import javax.swing.event.EventListenerList;
import org.allbinary.thread.SynchObject;

public class MyGraphicItemEventService
{
   private static final SynchObject CLASS_LOCK_OBJECT = new SynchObject();

   private static EventListenerList listenerList =
            new EventListenerList();
      
   public static String DELETE = "delete";
   public static String DESELECT = "deselect";
   public static String SELECT = "select";
   public static String DUPLICATE = "duplicate";
   public static String ROTATE = "rotate";
   //private static String CUT = "cut";
   //private static String PASTE = "paste";

   private MyGraphicItemEventService()
   {      
   }
    
   public static void addListener(MyGraphicItemEventListener listener) 
   {
      synchronized (MyGraphicItemEventService.CLASS_LOCK_OBJECT) {
      //MyGraphicItemEventListener.class
      MyGraphicItemEventService.listenerList.add((Class<EventListener>) (Class<?>) listener.getClass(), (EventListener) listener);
      }
   }

   public static void removeListener(MyGraphicItemEventListener listener) 
   {
      synchronized (MyGraphicItemEventService.CLASS_LOCK_OBJECT) {
      //MyGraphicItemEventListener.class
      MyGraphicItemEventService.listenerList.remove((Class<EventListener>) (Class<?>) listener.getClass(), (EventListener) listener);
      }
   }
       
   public static void fire(MyGraphicItemEvent evt) 
           throws Exception
   {
      synchronized (MyGraphicItemEventService.CLASS_LOCK_OBJECT) {
      Object[] listeners = listenerList.getListenerList();
      
      for (int i=0; i<listeners.length; i+=2) 
      {
         //MyGraphicItemEventListener.class
         if (listeners[i]==listeners[i+1].getClass()) 
         {
            if(evt.getCommand().compareTo(MyGraphicItemEventService.SELECT)==0)
            {
               ((MyGraphicItemEventListener)listeners[i+1]).highlight(evt);
            }
            else
            if(evt.getCommand().compareTo(MyGraphicItemEventService.DESELECT)==0)
            {
               ((MyGraphicItemEventListener)listeners[i+1]).deselect(evt);
            }
            else
            if(evt.getCommand().compareTo(MyGraphicItemEventService.DELETE)==0)
            {
               ((MyGraphicItemEventListener)listeners[i+1]).delete(evt);
            }
            else
            if(evt.getCommand().compareTo(MyGraphicItemEventService.DUPLICATE)==0)
            {
               ((MyGraphicItemEventListener)listeners[i+1]).duplicate(evt);
            }               
            else
            if(evt.getCommand().compareTo(MyGraphicItemEventService.ROTATE)==0)
            {
               ((MyGraphicItemEventListener)listeners[i+1]).rotate(evt);
            }               
         }
      }
      }
   }   
}
