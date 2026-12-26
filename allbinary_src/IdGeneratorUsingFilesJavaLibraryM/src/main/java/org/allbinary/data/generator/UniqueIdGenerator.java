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
package org.allbinary.data.generator;

import java.io.IOException;

import org.allbinary.logic.communication.log.LogUtil;
import org.allbinary.logic.io.AbDataInputStream;
import org.allbinary.logic.io.AbDataOutputStream;
import org.allbinary.logic.io.AbFileInputStream;
import org.allbinary.logic.io.AbFileOutputStream;
import org.allbinary.logic.io.DataOutputStreamFactory;
import org.allbinary.logic.io.StreamUtil;
import org.allbinary.logic.io.file.AbFile;
import org.allbinary.string.CommonStrings;
import org.allbinary.logic.communication.log.config.type.LogConfigTypeFactory;
import org.allbinary.logic.communication.log.config.type.LogConfigTypes;

public class UniqueIdGenerator implements IdGeneratorInterface
{
    private final Object lockObject = new Object();

    protected final LogUtil logUtil = LogUtil.getInstance();

    public static final String EXT = ".unq";
            
   //private String uniqueIdFile;
   private AbFile newFile;
   private long id = 0;

   public UniqueIdGenerator()
   {
   }
   
   public void initialize(final int value)
   {
      try
      {
         this.newFile.createNewFile();

         final AbDataOutputStream idData =
             DataOutputStreamFactory.getInstance().getInstanceForAbFile(this.newFile);

         idData.writeLong(value);

      }catch(Exception e)
      {
         if(LogConfigTypes.LOGGING.contains(LogConfigTypeFactory.getInstance().IDLOGGING))
         {
             final CommonStrings commonStrings = CommonStrings.getInstance();
            this.logUtil.put(commonStrings.EXCEPTION, this, "initialize", e);
         }
         
      }
   }
   
   public void setFile(final String filePathName, final String name) throws Exception
   {
       synchronized (this.lockObject) {
       //uniqueIdFile=filePathName;
       this.newFile = AbFile.createAbFile(filePathName);
       }
   }
   
   public String getNext() throws IOException
   {
       synchronized (this.lockObject) {
	   AbDataInputStream idData = null;
	   AbDataOutputStream idOutData = null;
      try
      {
    	 final AbFileInputStream idFile = AbFileInputStream.createFromAbFile(this.newFile);
    	 idData = new AbDataInputStream(idFile);
    	 
         this.id = idData.readLong();
         
         final AbFileOutputStream idOutFile = AbFileOutputStream.createFromAbFile(this.newFile);
         idOutData = new AbDataOutputStream(idOutFile);
         idOutData.writeLong(this.id + 1);
         
         final Long idLong = new Long(this.id);
         return idLong.toString();
      }catch(Exception e)
      {
         if(LogConfigTypes.LOGGING.contains(LogConfigTypeFactory.getInstance().IDLOGGING))
         {
             final CommonStrings commonStrings = CommonStrings.getInstance();
            this.logUtil.put(commonStrings.EXCEPTION, this, "getNext", e);
         }
         return "Error";
      }
      finally
      {
    	  StreamUtil.getInstance().close(idData);
    	  StreamUtil.getInstance().close(idOutData);
      }      
       }
   }
}
