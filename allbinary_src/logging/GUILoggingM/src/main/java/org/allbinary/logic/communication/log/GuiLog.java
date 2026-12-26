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
package org.allbinary.logic.communication.log;

import java.awt.*;

import javax.swing.*;

import org.allbinary.string.CommonStrings;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

public class GuiLog
{
    private final Object lockObject = new Object();

    //protected final LogUtil logUtil = LogUtil.getInstance();

    private static final GuiLog instance = new GuiLog();

    /**
     * @return the instance
     */
    public static GuiLog getInstance()
    {
        return GuiLog.instance;
    }

    private final LogFormatUtil logFormatUtil = LogFormatUtil.getInstance();

    private final CommonStrings commonStrings = CommonStrings.getInstance();

   private GuiLog()
   {
   }
   
   public void showDialog(String msg)
   {
      synchronized (this.lockObject) {
      JDialog error = new JDialog();
      int size = msg.length() * 9;      
      int x = size;
      if(x>550)
         x=550;
      error.getContentPane().setLayout(new GridLayout(1,1));
      if(size>255)
      {
         int y = 550;
         error.setSize(x,y);
         error.getContentPane().add(new JScrollPane(new JTextArea(msg)));
      }
      else
      if(size>0)
      {
         int y = 50;
         error.setSize(x,y);
         error.getContentPane().add(new JScrollPane(new JLabel(msg)));
      }      
      error.show();      
      }
   }
         
   public String put(
   String specialMessage,
   Object object,
   String functionName)
   {
      synchronized (this.lockObject) {
      return this.put(specialMessage,object,functionName,null);
      }
   }
   
   public String put(
   String specialMessage,
   Object object,
   String functionName,
   Exception exception)
   {
      synchronized (this.lockObject) {
      try
      {
         String data = this.logFormatUtil.get(specialMessage, 
               object.getClass().getName(), functionName, exception);
         this.showDialog(data);
         System.out.println(data);
         return data;
      }
      catch (Exception e)
      {
          PreLogUtil.putOE(this.commonStrings.EXCEPTION, this, "put", e);
         return "Logging Error";
      }
      }
   }

   public String put(
   String specialMessage,
   String className,
   String functionName)
   {
      synchronized (this.lockObject) {
      return this.put(specialMessage, className, functionName, null);
      }
   }
   
   public String put(
   String specialMessage,   
   String className,
   String functionName,
   Exception exception)
   {      
      synchronized (this.lockObject) {
      try
      {
         String data = this.logFormatUtil.get(specialMessage, 
               className, functionName, exception);
         this.showDialog(data);
         System.out.println(data);
         return data;
      }
      catch (Exception e)
      {
          PreLogUtil.putOE(this.commonStrings.EXCEPTION, this, "put", e);
         return "Logging Error";
      }
      }
   }
}