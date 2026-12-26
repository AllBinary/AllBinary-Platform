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
package org.allbinary.logic.system.security.licensing;

import javax.microedition.lcdui.CommandListener;
import org.allbinary.thread.SynchObject;

/**
 *
 * @author user
 */
public class LicenseUtil {
    private final SynchObject lockObject = new SynchObject();

    private static final LicenseUtil instance = new LicenseUtil();

    public static LicenseUtil getInstance()
    {
        return LicenseUtil.instance;
    }

    /*
    public boolean isLicenseServerError(
            AbeLicenseInterface licenseInterface)
    {
        return false;
    }
     */

    public void init()
    {
    }

    public boolean isRunning()
    {
        synchronized (this.lockObject) {
        return false;
        }
    }

    public void setRunning(boolean running)
    {
        synchronized (this.lockObject) {
        }
    }
    
    public boolean shouldWait(CommandListener commandListener)
    {
        return this.isRunning();
    }

}
