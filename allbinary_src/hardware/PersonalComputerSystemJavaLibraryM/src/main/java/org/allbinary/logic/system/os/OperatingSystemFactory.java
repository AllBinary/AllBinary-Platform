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
package org.allbinary.logic.system.os;

import org.allbinary.logic.communication.log.Log;
import org.allbinary.logic.communication.log.LogFactory;
import org.allbinary.logic.communication.log.LogUtil;
import org.allbinary.logic.communication.log.config.type.LogConfigTypeFactory;
import org.allbinary.logic.communication.log.config.type.LogConfigTypes;
import org.allbinary.logic.string.StringMaker;
import org.allbinary.logic.string.StringUtil;
import org.allbinary.logic.system.os.linux.LinuxOperatingSystemFactory;
import org.allbinary.logic.system.os.solaris.SolarisOperatingSystemFactory;
import org.allbinary.logic.system.os.windows.WindowsOperatingSystemFactory;
import org.allbinary.string.CommonStrings;

public class OperatingSystemFactory
{
    private final Object lockObject = new Object();

    protected final LogUtil logUtil = LogUtil.getInstance();

    private static final OperatingSystemFactory instance = new OperatingSystemFactory();

    /**
     * @return the instance
     */
    public static OperatingSystemFactory getInstance()
    {
        return OperatingSystemFactory.instance;
    }
    
    private final CommonStrings commonStrings = CommonStrings.getInstance();

    private GenericOperatingSystem genericOperatingSystem = NoOperatingSystem.NO_OPERATING_SYSTEM;
    private boolean hasDetected = false;
    
    private OperatingSystemFactory()
    {
    }
    
    public GenericOperatingSystem getOperatingSystemInstance() //throws Exception
    {
        synchronized (this.lockObject) {
        try
        {
            final OperatingSystems operatingSystems = OperatingSystems.getInstance();
            final SystemProperties systemProperties = SystemProperties.getInstance();
            final String osName = systemProperties.getName();
            final String osArch = systemProperties.getArch();
            final String osVersion = systemProperties.getVersion();
            
            if(!this.hasDetected)
            {
                this.logUtil.putF("osName: " + osName, this, this.commonStrings.GET_INSTANCE);
                
                this.hasDetected = true;
                if(osName.indexOf(operatingSystems.LINUX) >= 0)
                {
                    if(LogConfigTypes.LOGGING.contains(LogConfigTypeFactory.getInstance().FACTORYERROR))
                    {
                        this.logUtil.putF("Found a Linux OS", this, this.commonStrings.GET_INSTANCE);
                    }
                    
                    this.genericOperatingSystem =
                        LinuxOperatingSystemFactory.getInstance().getOperatingSystemInstance();
                }
                else if(osName.indexOf(operatingSystems.WINDOWS) >= 0)
                {
                    if(LogConfigTypes.LOGGING.contains(LogConfigTypeFactory.getInstance().FACTORYERROR))
                    {
                        this.logUtil.putF("Found a Windows OS", this, this.commonStrings.GET_INSTANCE);
                    }
                    this.genericOperatingSystem =
                        WindowsOperatingSystemFactory.getInstance().getOperatingSystemInstance();
                }
                else if(osName.indexOf(operatingSystems.SOLARIS) >= 0)
                {
                    if(LogConfigTypes.LOGGING.contains(LogConfigTypeFactory.getInstance().FACTORYERROR))
                    {
                        this.logUtil.putF("Found a Solaris OS", this, this.commonStrings.GET_INSTANCE);
                    }
                    
                    this.genericOperatingSystem =
                        SolarisOperatingSystemFactory.getInstance().getOperatingSystemInstance();
                }
                else
                {
                    throw new Exception(new StringMaker().append("OS Not Supported: ").append(osName).toString());
                }
                
                Log log = LogFactory.getInstanceF(new StringMaker().append("OperatingSystem Info: ").append(StringUtil.getInstance().toString(this.genericOperatingSystem)).toString(), this, this.commonStrings.GET_INSTANCE);
                System.out.println(log.toString());
                this.logUtil.putL(log);

            }
                        
            return this.genericOperatingSystem;
        }
        catch(Exception e)
        {
            if(LogConfigTypes.LOGGING.contains(LogConfigTypeFactory.getInstance().FACTORYERROR))
            {
                this.logUtil.put(this.commonStrings.EXCEPTION, this, this.commonStrings.GET_INSTANCE, e);
            }
            //throw e;
            return NoOperatingSystem.NO_OPERATING_SYSTEM;
        }
        }
    }
}
