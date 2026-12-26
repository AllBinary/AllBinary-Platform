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
package org.allbinary.media.audio;

import java.io.InputStream;

import javax.microedition.media.Player;
import org.allbinary.TsUtil;

import org.allbinary.graphics.canvas.transition.progress.ProgressCanvasFactory;
import org.allbinary.logic.communication.log.LogUtil;
import org.allbinary.logic.string.StringUtil;
import org.allbinary.string.CommonStrings;
import org.allbinary.thread.SynchObject;

//NotDeviceSpecificNoMediaMIDP1Library
public class AllBinaryMediaManager {
    private static final SynchObject CLASS_LOCK_OBJECT = new SynchObject();

    //protected final LogUtil logUtil = LogUtil.getInstance();


    private static final String THIS = "AllBinaryMediaManagerNoMediaMIDP1";
    
    private AllBinaryMediaManager() {
    }

    /**
     * @return the muted
     */
    public static boolean isMuted() {
        return false;
    }

    /**
     * @param aMuted the muted to set
     */
    public static void setMuted(boolean aMuted) {

    }

    public static boolean update() {
        return true;
    }

    public static void init(SoundsFactoryInterface soundsFactoryInterface)
        throws Exception {
        final LogUtil logUtil = LogUtil.getInstance();
        final CommonStrings commonString = CommonStrings.getInstance();
        logUtil.putF(commonString.START, AllBinaryMediaManager.THIS, commonString.INIT);
        ProgressCanvasFactory.getInstance().addNormalPortion(50, "Media Manager");

        new Sounds(soundsFactoryInterface).init();
    }

    public static void shutdown(SoundsFactoryInterface soundsFactoryInterface)
        throws Exception {

        new Sounds(soundsFactoryInterface).stopAll();

        new Sounds(soundsFactoryInterface).closeAll();

        TsUtil.getInstance().gc();
    }

    public static Player createPlayerFromInputStream(InputStream stream, String type)
    {
        final LogUtil logUtil = LogUtil.getInstance();
        final CommonStrings commonString = CommonStrings.getInstance();
        logUtil.putF(commonString.START, AllBinaryMediaManager.THIS, "creatPlayer(InputStream)");
        return (Player) NoPlayer.NO_PLAYER;
    }

    public static Player createPlayer(String locator) {
        final LogUtil logUtil = LogUtil.getInstance();
        final CommonStrings commonString = CommonStrings.getInstance();
        logUtil.putF(commonString.START, AllBinaryMediaManager.THIS, "creatPlayer(locator)");
        return (Player) NoPlayer.NO_PLAYER;
    }

    public static void playTone(int frequency, int time, int volume) {
        synchronized (AllBinaryMediaManager.CLASS_LOCK_OBJECT) {
        //"MIDP 1.0 does not have playTone"
        }
    }

    public static String[] getSupportedContentTypes(String protocol) {
        return StringUtil.getInstance().getArrayInstance();
    }

    public static String[] getSupportedProtocols(String content_type) {
        return StringUtil.getInstance().getArrayInstance();
    }
}
