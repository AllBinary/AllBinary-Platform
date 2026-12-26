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
package org.allbinary.logic.communication.smtp.queue;


import javax.mail.Transport;

import org.allbinary.logic.communication.log.LogUtil;
import org.allbinary.logic.communication.smtp.EmailInterface;
import org.allbinary.logic.util.queue.BasicQueue;
import org.allbinary.logic.communication.log.config.type.LogConfigTypeFactory;
import org.allbinary.logic.communication.log.config.type.LogConfigTypes;
import org.allbinary.thread.SynchObject;

public class BasicEmailQueue extends BasicQueue
   implements EmailQueueInterface
{
    private static final SynchObject CLASS_LOCK_OBJECT = new SynchObject();

    protected final LogUtil logUtil = LogUtil.getInstance();

	private static final BasicEmailQueue instance = new BasicEmailQueue();
	
   private static BasicEmailQueue basicEmailQueue;

   private BasicEmailQueue()
   {
   }

   public static BasicEmailQueue getInstance()
   {
      synchronized (BasicEmailQueue.CLASS_LOCK_OBJECT) {
      if(BasicEmailQueue.basicEmailQueue == null)
      {
         BasicEmailQueue.basicEmailQueue = new BasicEmailQueue();
      }
      return BasicEmailQueue.basicEmailQueue;
      }
   }

   public boolean offer(EmailInterface emailInterface)
      throws Exception
   {
      synchronized (this.lockObject) {
      this.offer((Object) emailInterface);
      this.post(emailInterface);
      return true;
      }
   }

   private void remove(EmailInterface emailInterface) 
   {
      synchronized (this.lockObject) {
      this.remove((Object) emailInterface);
      }
   }

   public EmailInterface remove()
   {
      synchronized (this.lockObject) {
      return null;
      }
   }

   private void post(EmailInterface emailInterface) 
      throws Exception
   {
      synchronized (this.lockObject) {
      if(this.send(emailInterface))
      {
         this.remove(emailInterface);
         this.processAllUnsent();
      }
      }
   }

   protected void processAllUnsent() throws Exception
   {
      synchronized (this.lockObject) {
      final int size = queueVector.size();
      for(int index = 0; index < size; index++)
      {
         EmailInterface emailInterface = (EmailInterface) queueVector.get(index);
         
         if(this.send(emailInterface))
         {
             //if(emailInterface.getEvent())
             this.remove(emailInterface);
             this.processAllUnsent();
         }
      }
      }
   }

   private boolean send(EmailInterface emailInterface)
   {
      synchronized (this.lockObject) {
      try
      {
         //Should start thread here
         if(LogConfigTypes.LOGGING.contains(LogConfigTypeFactory.getInstance().EMAILLOGGING))
         {
            this.logUtil.putF("Sending: " + emailInterface.log(), this, "send");
         }
         
         Transport.send(emailInterface.getMimeMessage());

         if(LogConfigTypes.LOGGING.contains(LogConfigTypeFactory.getInstance().EMAILLOGGING))
         {
            this.logUtil.putF("Email Send Debug: " + emailInterface.getDebugInfo(), this, "send");
         }
         return true;
      }
      catch(Exception e)
      {
         //userEmailInfoEvent
         //Should fire email send event error
         if(LogConfigTypes.LOGGING.contains(LogConfigTypeFactory.getInstance().EMAILLOGGING))
         {
            this.logUtil.put("Failed Email Send Debug: " + emailInterface.getDebugInfo(), this, "send", e);
         }
         return false;
      }
      }
   }
}