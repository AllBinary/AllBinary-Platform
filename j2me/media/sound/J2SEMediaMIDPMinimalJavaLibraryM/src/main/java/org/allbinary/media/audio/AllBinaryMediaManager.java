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

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

import javax.microedition.media.Manager;
import javax.microedition.media.MediaException;
import javax.microedition.media.Player;
import org.allbinary.TsUtil;

import org.allbinary.audio.AudioContentTypeDataFactory;
import org.allbinary.data.resource.ResourceUtil;
import org.allbinary.game.configuration.feature.Features;
import org.allbinary.game.configuration.feature.GameFeatureFactory;
import org.allbinary.graphics.canvas.transition.progress.ProgressCanvasFactory;
import org.allbinary.logic.NullUtil;
import org.allbinary.logic.communication.log.LogUtil;
import org.allbinary.string.CommonStrings;
import org.allbinary.thread.SynchObject;

//J2SEMediaMIDPMinimalJavaLibrary
public class AllBinaryMediaManager {
    private static final SynchObject CLASS_LOCK_OBJECT = new SynchObject();

    //protected final LogUtil logUtil = LogUtil.getInstance();


    private static final String THIS = "AllBinaryMediaManagerPC";
    
    private AllBinaryMediaManager() {
    }

    /**
     * @return the muted
     */
    public static boolean isMuted()
    {
        return false;
    }

    /**
     * @param aMuted the muted to set
     */
    public static void setMuted(final boolean aMuted)
    {

    }

    public static boolean update()
    {
        return true;
    }

    public static void init(final SoundsFactoryInterface soundsFactoryInterface)
            throws Exception {

        final LogUtil logUtil = LogUtil.getInstance();
        final CommonStrings commonString = CommonStrings.getInstance();
        logUtil.putF(commonString.START, AllBinaryMediaManager.THIS, commonString.INIT);
        ProgressCanvasFactory.getInstance().addNormalPortion(50, "Media Manager");

        new Sounds(soundsFactoryInterface).init();
    }

    public static void shutdown(final SoundsFactoryInterface soundsFactoryInterface)
            throws Exception {
        
        new Sounds(soundsFactoryInterface).stopAll();

        new Sounds(soundsFactoryInterface).closeAll();

        TsUtil.getInstance().gc();
    }
    
    private static final String CREATE_PLAYER = "createPlayer";
    
    public static Player createPlayer(final String resource) throws Exception {
        if (resource != null && Manager.TONE_DEVICE_LOCATOR != null && resource.startsWith(Manager.TONE_DEVICE_LOCATOR)) {
            return AllBinaryMediaManager.createPlayerFromInputStream(new ByteArrayInputStream(NullUtil.getInstance().NULL_BYTE_ARRAY), AudioContentTypeDataFactory.getInstance().MIME_AUDIO_TONE.getName());
        } else
        if (Features.getInstance().isFeature(GameFeatureFactory.getInstance().SOUND))
        {
            try
            {
                //logUtil.putF(resource, THIS, CREATE_PLAYER);
                
                final InputStream inputStream =
                    ResourceUtil.getInstance().getResourceAsStream(resource);

                final BufferedInputStream bufferedInputStream =
                    new BufferedInputStream(inputStream);

                return new PCClipWavPlayer(bufferedInputStream);
            }
            catch (Exception e)
            {
                final LogUtil logUtil = LogUtil.getInstance();
                final CommonStrings commonString = CommonStrings.getInstance();
                logUtil.put(commonString.EXCEPTION, AllBinaryMediaManager.THIS, CREATE_PLAYER, e);
                return NoPlayer.NO_PLAYER;
            }
        }
        else
        {
            return NoPlayer.NO_PLAYER;
        }
    }

    public static Player createPlayerFromInputStream(final InputStream stream, final String type)
            throws IOException, MediaException {
       
       throw new MediaException("No Impl");
    }

    public static void playTone(final int frequency, final int time, final int volume)
            throws MediaException {
       synchronized (AllBinaryMediaManager.CLASS_LOCK_OBJECT) {
       throw new MediaException("No Impl");
       }
    }

    public static boolean isInitialized() {
        return true;
    }
}
