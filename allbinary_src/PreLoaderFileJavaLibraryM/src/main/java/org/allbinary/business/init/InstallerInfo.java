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
package org.allbinary.business.init;

import org.allbinary.globals.PATH_GLOBALS;
import org.allbinary.globals.URLGLOBALS;
import org.allbinary.logic.communication.log.LogUtil;
import org.allbinary.logic.io.AbDataInputStream;
import org.allbinary.logic.io.AbDataOutputStream;
import org.allbinary.logic.io.AbFileLocalInputStream;
import org.allbinary.logic.io.DataOutputStreamFactory;
import org.allbinary.logic.io.file.AbFile;
import org.allbinary.logic.io.path.AbPath;
import org.allbinary.logic.string.StringUtil;
import org.allbinary.logic.system.security.crypt.DatabaseEncoder;
import org.allbinary.logic.system.security.crypt.WeakCrypt;
import org.allbinary.logic.communication.log.config.type.LogConfigTypeFactory;
import org.allbinary.logic.communication.log.config.type.LogConfigTypes;

public class InstallerInfo
{
    private static final Object CLASS_LOCK_OBJECT = new Object();
    private final Object lockObject = new Object();

    protected final LogUtil logUtil = LogUtil.getInstance();

	private static final InstallerInfo instance = new InstallerInfo();
	
   private static final String INITFILENAME = "installerdata.dat";    

   //private static final String PACKAGE = "/allbinary//init/";
   private static final String PACKAGE = PATH_GLOBALS.getInstance().INIT_PATH;
   
   private static String userName = StringUtil.getInstance().EMPTY_STRING;
   private static String password = StringUtil.getInstance().EMPTY_STRING;
      
   private static boolean hasRead = false;
   
   public InstallerInfo()
   {
   }
   
   public void write() throws Exception
   {
      synchronized (this.lockObject) {
      AbPath FILEABPATH = 
         new AbPath(URLGLOBALS.getMainPath() + InstallerInfo.PACKAGE, InstallerInfo.INITFILENAME);
      try
      {
         AbFile newFile = AbFile.createAbFileFromAbPath(FILEABPATH);
         newFile.createNewFile();

         AbDataOutputStream dataOutputStream =
             DataOutputStreamFactory.getInstance().getInstanceForAbFile(newFile);
         
         byte[] cryptedUserName = new WeakCrypt(1).encrypt(this.getUserName()).getBytes();
         byte[] cryptedPassword = new WeakCrypt(2).encrypt(this.getPassword()).getBytes();
         
         dataOutputStream.writeUTF(DatabaseEncoder.encode(cryptedUserName));
         dataOutputStream.writeUTF(DatabaseEncoder.encode(cryptedPassword));
         InstallerInfo.hasRead = false;
      }
      catch(Exception e)
      {
         if(LogConfigTypes.LOGGING.contains(LogConfigTypeFactory.getInstance().PRELOADERERROR))
         {         
            this.logUtil.putF("Failed", this, "write");
         }
         throw e;
      }      
      }
   }
      
   private void read() throws Exception
   {
      synchronized (this.lockObject) {
      AbPath FILEABPATH = 
         new AbPath(URLGLOBALS.getMainPath() + InstallerInfo.PACKAGE, InstallerInfo.INITFILENAME);
      try
      {
         AbFile file = AbFile.createAbFileFromAbPath(FILEABPATH);
         if(file.isFile())
         {
            AbFileLocalInputStream iFile = new AbFileLocalInputStream(file);
            AbDataInputStream iData = new AbDataInputStream(iFile);

            String decryptedUserName = new String(DatabaseEncoder.decode(iData.readUTF()));
            String decryptedPassword = new String(DatabaseEncoder.decode(iData.readUTF()));
            
            this.setUserName(new WeakCrypt(1).decrypt(decryptedUserName));
            this.setPassword(new WeakCrypt(2).decrypt(decryptedPassword));
         }
         else
         {
            if( LogConfigTypes.LOGGING.contains(LogConfigTypeFactory.getInstance().PRELOADER))
            {
               this.logUtil.putF("Not a File - Failed Loading: " + FILEABPATH.toString(), this, "read");
            }
         }         
      }
      catch(Exception e)
      {
         if(LogConfigTypes.LOGGING.contains(LogConfigTypeFactory.getInstance().PRELOADERERROR))
         {         
            this.logUtil.putF("Failed", this, "read");
         }
      }
      }
   }

   public static void setHasRead(boolean value)
   {
      synchronized (InstallerInfo.CLASS_LOCK_OBJECT) {
      InstallerInfo.hasRead = value;
      }
   }
   
   public void setUserName(String userName)
   {
      InstallerInfo.userName = userName;
   }

   public void setPassword(String password)
   {
      InstallerInfo.password = password;
   }

   private void updateIfNeeded() throws Exception
   {
      synchronized (this.lockObject) {
      if(!InstallerInfo.hasRead)
      {
         InstallerInfo.hasRead = true;
         this.read();
         if(InstallerInfo.userName == null || InstallerInfo.password == null)
         {
            if( LogConfigTypes.LOGGING.contains(LogConfigTypeFactory.getInstance().PRELOADER))
            {
               this.logUtil.putF("Failed", this, "updateIfNeeded");
            }
            //throw new InitException();
         }
      }            
      }
   }
   
   public String getUserName() throws Exception
   {      
      this.updateIfNeeded();
      return InstallerInfo.userName;
   }   

   public String getPassword() throws Exception
   {      
      this.updateIfNeeded();
      return InstallerInfo.password;
   }
   
   public boolean isValid(String userName, String password) throws Exception
   {
      this.updateIfNeeded();
      if(this.userName != null && this.userName.compareTo(userName)==0 &&
         this.password != null && this.password.compareTo(password)==0)
      {
         return true;
      }
      return false;
   }
}
