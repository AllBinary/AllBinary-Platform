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
package org.allbinary.logic.communication.smtp.event.handler;


import org.allbinary.util.BasicArrayList;
import org.allbinary.util.BasicArrayListD;
import org.allbinary.logic.StdUtil;

import org.allbinary.logic.communication.smtp.event.EmailEvent;
import org.allbinary.logic.communication.smtp.event.UserEmailEventListenerInterface;
import org.allbinary.logic.communication.smtp.event.UserEmailEventNameData;
import org.allbinary.logic.communication.smtp.info.EmailInfo;
import org.allbinary.thread.SynchObject;
   
public class UserEmailEventHandler
{
   private final SynchObject lockObject = new SynchObject();

   private BasicArrayList emailVector;
   private EmailInfo emailInfo;
   private UserEmailEventNameData userEmailEventNameData;
   
   public UserEmailEventHandler()
   {
      this.emailVector = new BasicArrayListD();
   }
   
   public void receiveEmailInfo(
      UserEmailEventNameData userEmailEventNameData, EmailInfo emailInfo)
      throws Exception
   {
      synchronized (this.lockObject) {
      this.userEmailEventNameData = userEmailEventNameData;
      this.emailInfo = emailInfo;
      this.fireEmailEvent();
      }
   }
   
   public void addListener(BasicArrayList vector)
   {
      synchronized (this.lockObject) {
      final int size = vector.size();
      for(int index = 0; index < size; index++)
      {
         UserEmailEventListenerInterface userEmailEventListenerInterface =
            (UserEmailEventListenerInterface) vector.get(index);
         this.addListener(userEmailEventListenerInterface);
      }
      }
   }
   
   public void addListener(
      UserEmailEventListenerInterface emailEventListenerInterface)
   {
      synchronized (this.lockObject) {
      this.emailVector.add(emailEventListenerInterface);
      }
   }
   
   public void removeListener(
      UserEmailEventListenerInterface emailEventListenerInterface)
   {
      synchronized (this.lockObject) {
      this.emailVector.remove(emailEventListenerInterface);
      }
   }
   
   public void fireEmailEvent() throws Exception
   {
      synchronized (this.lockObject) {
      EmailEvent emailEvent = new EmailEvent(this,
         this.userEmailEventNameData, this.emailInfo, 0);
      final int size = this.emailVector.size();
      for(int index = 0; index < size; index++)
      {
         UserEmailEventListenerInterface emailEventListenerInterface =
            (UserEmailEventListenerInterface) this.emailVector.get(index);
         
         emailEventListenerInterface.onEmailSendRequest(emailEvent);
      }
      }
   }
}