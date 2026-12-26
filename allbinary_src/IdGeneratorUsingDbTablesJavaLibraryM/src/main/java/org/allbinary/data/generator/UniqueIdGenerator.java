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
import org.allbinary.util.BasicArrayList;
import org.allbinary.util.BasicArrayListD;
import org.allbinary.data.tables.generator.IdGeneratorEntity;
import org.allbinary.data.tables.generator.IdGeneratorEntityFactory;
import org.allbinary.logic.StdUtil;

import org.allbinary.string.CommonStrings;

import org.allbinary.logic.communication.log.LogUtil;
import org.allbinary.logic.communication.log.config.type.LogConfigTypeFactory;
import org.allbinary.logic.communication.log.config.type.LogConfigTypes;

public class UniqueIdGenerator implements IdGeneratorInterface
{
    private final Object lockObject = new Object();

    protected final LogUtil logUtil = LogUtil.getInstance();

    public static final String EXT = ".unq";
    
    private final IdGeneratorEntity idGeneratorEntity;
    
    private String name;
    
   public UniqueIdGenerator()
   {
       this.idGeneratorEntity = (IdGeneratorEntity) IdGeneratorEntityFactory.getInstance();
   }
   
   public void initialize(int value)
   {
      try
      {
          BasicArrayList vector = new BasicArrayListD();
          vector.add(this.name);
          vector.add(Long.valueOf(value).toString());
          this.idGeneratorEntity.insert(vector);
      }catch(Exception e)
      {
         if(LogConfigTypes.LOGGING.contains(LogConfigTypeFactory.getInstance().IDLOGGING))
         {
             final CommonStrings commonStrings = CommonStrings.getInstance();
            this.logUtil.put(commonStrings.EXCEPTION, this, "initialize", e);
         }
      }
   }
   
   public void setFile(String filePathName, String name) throws Exception
   {
       synchronized (this.lockObject) {
       this.name = name;
       }
   }
   
   public String getNext() throws IOException
   {
       synchronized (this.lockObject) {
       try
       {
           Long idLong = this.idGeneratorEntity.get(this.name);
           
           Long newValue = Long.valueOf(idLong.longValue() + 1);
           
           this.idGeneratorEntity.update(this.name, newValue);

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
       }
   }
}
