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
package org.allbinary.logic.io.file.path;

import org.allbinary.logic.communication.log.LogUtil;
import org.allbinary.logic.io.file.FilePathData;
import org.allbinary.logic.io.path.AbFilePath;
import org.allbinary.logic.io.path.AbPath;
import org.allbinary.logic.io.path.AbPathData;
import org.allbinary.logic.string.StringUtil;
import org.allbinary.logic.string.StringValidationUtil;
import org.allbinary.logic.communication.log.config.type.LogConfigTypeFactory;
import org.allbinary.logic.communication.log.config.type.LogConfigTypes;
import org.allbinary.thread.SynchObject;

//Used to correct user input for paths
public class AbPathUtilOld
{
    private final SynchObject lockObject = new SynchObject();

    protected final LogUtil logUtil = LogUtil.getInstance();
  
    private static final AbPathUtilOld instance = new AbPathUtilOld();

    public static final AbPathUtilOld getInstance() {
        return AbPathUtilOld.instance;
    }

    private final AbPathData abPathData = AbPathData.getInstance();    
    private final FilePathData filePathData = FilePathData.getInstance();
	
   private static final int MIN = 4;
   
   private AbPathUtilOld()
   {
   }

   public String getExtension(AbFilePath abFilePath) 
      throws Exception
   {
      return this.getExtension(abFilePath.toString());
   }

   public String getExtension(AbPath abPath) 
      throws Exception
   {
      return this.getExtension(abPath.toString());
   }

   public String getExtension(String filePath) throws Exception
   {
      if(filePath.length() < AbPathUtilOld.MIN)
      {
         //assuming the extension is 3 characters with a seperator
         throw new Exception("Could not be a file path since its less that 4 characters");
      }

      int beginIndex = filePath.length() - AbPathUtilOld.MIN;

      String extension = filePath.substring(beginIndex + 1);

      if(LogConfigTypes.LOGGING.contains(LogConfigTypeFactory.getInstance().VIEW))
      {
         this.logUtil.putF("FileExtension: " + extension, this, "getExtension()");
      }

      return extension;
   }

   public String getWithoutExtension(AbFilePath abFilePath) 
      throws Exception
   {
      return this.getWithoutExtension(abFilePath.toString());
   }
   
   public String getWithoutExtension(AbPath abPath) 
      throws Exception
   {
      return this.getWithoutExtension(abPath.toString());
   }
   
   public String getWithoutExtension(String filePath) throws Exception
   {
      if(filePath.length() < AbPathUtilOld.MIN)
      {
         //assuming the extension is 3 characters with a seperator
         throw new Exception("Could not be a file path since its less that 4 characters");
      }

      int endIndex = filePath.length() - AbPathUtilOld.MIN;

      String pathWithoutExtension = filePath.substring(0, endIndex);

      if(LogConfigTypes.LOGGING.contains(LogConfigTypeFactory.getInstance().VIEW))
      {
         this.logUtil.putF("FileWithoutExtension: " + pathWithoutExtension, this, "getWithoutExtension()");
      }
      return pathWithoutExtension;
   }

   public boolean isValid(String path)
   {
      if(this.isValidStart(path))
      {
         if(this.isValidEnd(path))
         {
            return true;
         }
      }
      return false;
   }

   private boolean isValidStart(String path)
   {
      if(path.charAt(0) == this.abPathData.SEPARATORCHAR)
      {
         return true;
      }
      else
      {
         return false;
      }
   }

   private boolean isValidEnd(String path)
   {
      if(StringValidationUtil.getInstance().isEmpty(path))
      {
         return false;
      }

      if(path.charAt(path.length()-1) == this.abPathData.SEPARATORCHAR)
      {
         return true;
      }
      else
      {
         return false;
      }
   }

   public String adjustStart(String path)
   {
      if(!this.isValidStart(path))
      {
         path = this.abPathData.SEPARATOR + path;
      }
      return path;
   }

   public String adjustEnd(String path)
   {
      if(!this.isValidEnd(path))
      {
         path = path + this.abPathData.SEPARATOR;
      }
      return path;
   }
   
   public String adjust(String path)
   {
      if(StringValidationUtil.getInstance().isEmpty(path))
      {
         return this.abPathData.SEPARATOR;
      }

      //Convert \ to / I.E. from dos/windows file path to uri/unix path
      if(path.indexOf("\\") >= 0)
      {
         path = path.replace('\\',this.abPathData.SEPARATORCHAR);
      }
      
      /*
      if(org.allbinary.logic.communication.log.config.type.LogConfigTypes.LOGGING.contains(org.allbinary.logic.communication.log.config.type.LogConfigTypeFactory.getInstance().FILE))
      {
         this.logUtil.putF("Path: " + path, this, "adjust");
      }
       */
      return path;
   }
   
   public String getNameFromPath(String categoryPath)
   {
      synchronized (this.lockObject) {
      int endIndex = categoryPath.lastIndexOf(this.abPathData.SEPARATOR);
      
      if(endIndex < 0)
      {
         endIndex = categoryPath.lastIndexOf(this.filePathData.SEPARATORCHAR);
      }

      if(endIndex < 0) return categoryPath;

      //if the last char is sep then use the last token as the name
      if(categoryPath.length() == endIndex + 1)
      {
         String categoryName = categoryPath.substring(0, endIndex);
         return this.getNameFromPath(categoryName);
      }
      else
      {
         String categoryName = categoryPath.substring(endIndex + 1);
         return categoryName;
      }
      }
   }

   public AbPath removeNameFromPath(String categoryPath) throws Exception
   {   
      synchronized (this.lockObject) {
      int endIndex = categoryPath.lastIndexOf(this.abPathData.SEPARATOR);

      if(endIndex < 0)
      {
         endIndex = categoryPath.lastIndexOf(this.filePathData.SEPARATORCHAR);
      }

      if(endIndex < 0)
      {
         return AbPath.createAbPath();
      }

      //if the last char is sep then use the last token as the name
      if(categoryPath.length() == endIndex + 1)
      {
         return this.removeNameFromPath(categoryPath.substring(0, endIndex - 1));
      }
      else
      {
         String categoryName = categoryPath.substring(0, endIndex);
         return new AbPath(categoryName, StringUtil.getInstance().EMPTY_STRING);
      }
      }
   }
}
