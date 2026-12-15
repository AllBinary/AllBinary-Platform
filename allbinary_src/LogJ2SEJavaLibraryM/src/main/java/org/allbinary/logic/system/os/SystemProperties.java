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

//ActualPlatform
import org.allbinary.logic.communication.log.PreLogUtil;
import org.allbinary.logic.string.StringMaker;
import org.allbinary.logic.string.StringUtil;
import org.allbinary.string.CommonSeps;
import org.allbinary.string.CommonStrings;

public class SystemProperties {

    private static final SystemProperties instance = new SystemProperties();

    /**
     * @return the instance
     */
    //ActualPlatform
    public static SystemProperties getInstance() {
        return SystemProperties.instance;
    }

    protected final CommonStrings commonStrings = CommonStrings.getInstance();
    
    private final String OS_NAME = "os.name";
    private final String OS_ARCH = "os.arch";
    private final String OS_VERSION = "os.version";
    private final String USER_HOME = "user.home";

    private SystemProperties() {
    }

    /*
     public String getJavaVersion()
     {
        return System.getProperty("java.version");
     }
     
     public String getFileSep()
     {
        return System.getProperty("file.separator");        
     }
     
     public String getLineSep()
     {
         return System.getProperty("line.separator");
     }
     
     public String getPathSep()
     {
         return System.getProperty("path.separator");
     }
     
     public String getClassVersion()
     {
         return System.getProperty("java.class.version");
     }
     
     public String getVendor()
     {         
         return System.getProperty("java.vendor");
     }
     
     public String getVendorUrl()
     {
         return System.getProperty("java.vendor.url");
     }
     */
    //ActualPlatform
    public String getName() {
        return System.getProperty(this.OS_NAME);
    }

    //ActualPlatform
    public String getArch() {
        return System.getProperty(this.OS_ARCH);
    }

    //ActualPlatform
    public String getVersion() {
        return System.getProperty(this.OS_VERSION);
    }

    public String getUserHomePath() {
        return System.getProperty(this.USER_HOME);
    }

    //ActualPlatform
    public String getJavaHome() //throws Exception
    {
        try {
            return System.getProperty("java.java.home");
        } catch (Exception e) {
            PreLogUtil.putOE(this.commonStrings.EXCEPTION, this, "getJavaHome()", e);
            return StringUtil.getInstance().NULL_STRING;
        }
    }

    //ActualPlatform
    public String getTempDir() 
        ///throws Exception
   {
      try {
            return System.getProperty("java.io.tmpdir");
        } catch (Exception e) {
            PreLogUtil.putOE(this.commonStrings.EXCEPTION, this, "getTempDir()", e);
            return StringUtil.getInstance().NULL_STRING;
        }
    }

    //ActualPlatform
    public String getLibraryPath() //throws Exception
    {
        try {
            return System.getProperty("java.library.path");
        } catch (Exception e) {
            PreLogUtil.putOE(this.commonStrings.EXCEPTION, this, "getLibraryPath()", e);
            return StringUtil.getInstance().NULL_STRING;
        }
    }

    public String getClassPath() //throws Exception
    {
        try {
            return System.getProperty("java.class.path");
        } catch (Exception e) {

            PreLogUtil.putOE(this.commonStrings.EXCEPTION, this, "getClassPath()", e);
            return StringUtil.getInstance().NULL_STRING;
        }
    }

    //ActualPlatform
    public String getUserHome()// throws Exception
    {
        try {
            return System.getProperty("user.home");
        } catch (Exception e) {
            PreLogUtil.putOE(this.commonStrings.EXCEPTION, this, "getUserHome()", e);
            return StringUtil.getInstance().NULL_STRING;
        }
    }

    //ActualPlatform
    public String getUserDir()// throws Exception
    {
        try {
            return System.getProperty("user.dir");
        } catch (Exception e) {
            PreLogUtil.putOE(this.commonStrings.EXCEPTION, this, "getUserDir()", e);
            return StringUtil.getInstance().NULL_STRING;
        }
    }

    //ActualPlatform
    public void printUsage(final Object object) {
        System.out.println(new StringMaker().append("Usage: java -cp ").append(this.getClassPath()).append(CommonSeps.getInstance().SPACE).append(object.getClass().getName()).toString());
    }
}
