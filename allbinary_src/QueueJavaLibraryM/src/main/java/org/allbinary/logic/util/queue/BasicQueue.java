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
package org.allbinary.logic.util.queue;

import org.allbinary.util.BasicArrayList;
import org.allbinary.util.BasicArrayListD;

public class BasicQueue
{
   protected final Object lockObject = new Object();

   protected final BasicArrayList queueVector = new BasicArrayListD();

   protected BasicQueue()
   {
   }

   protected boolean offer(Object object)
      throws Exception
   {
      synchronized (this.lockObject) {
      this.queueVector.add(object);
      return true;
      }
   }

   protected void remove(Object object)
   {
      synchronized (this.lockObject) {
      this.queueVector.remove(object);
      }
   }

   protected Object removeLast()
   {
      synchronized (this.lockObject) {
      Object object = this.queueVector.get(this.queueVector.size() - 1);
      this.queueVector.remove(object);
      return object;
      }
   }
}