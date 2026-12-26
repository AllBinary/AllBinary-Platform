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

import org.allbinary.thread.SynchObject;

public class LicenseInitInfoUtil
{
    private final SynchObject lockObject = new SynchObject();

    private static final LicenseInitInfoUtil instance = new LicenseInitInfoUtil();

    public static LicenseInitInfoUtil getInstance()
    {
        return LicenseInitInfoUtil.instance;
    }

    public final String INITFILENAME = "licenseinitdata.dat";
    public final String ABOUT = "about";
    public final String PRIVACY_POLICY = "privacy_policy";

    private final String OFFICIAL_ALLBINARY_SERVICES_SERVER = "https://services.allbinary.com/LicServ/serverssl.php";

    public void setFilePath(String filePath)
    {
        synchronized (this.lockObject) {
        }
    }

    private LicenseInitInfoUtil()
    {
    }

    public void write(LicenseInitInfo initData)
            throws Exception
    {
        synchronized (this.lockObject) {
        }
    }

    public LicenseInitInfo read() throws Exception
    {
        synchronized (this.lockObject) {
        return this.readAgain(0);
        }
    }

    //This does not work on Android LOL
    /*
    public static synchronized boolean exists() throws Exception
    {
        AbPath abPath = new AbPath(URLGLOBALS.getMainPath() + PATH_GLOBALS.INIT_PATH,
                INITFILENAME);
        
        return FileUtil.isFile(abPath);
    }
    */

    public LicenseInitInfo readAgain(int initializeCounter)
            throws Exception
    {
        synchronized (this.lockObject) {
        LicenseInitInfo licenseInitInfo = new LicenseInitInfo();
        licenseInitInfo.clearServers();

        //Add your servers here
        licenseInitInfo.addServer(this.OFFICIAL_ALLBINARY_SERVICES_SERVER);

        return licenseInitInfo;
        }
    }
}