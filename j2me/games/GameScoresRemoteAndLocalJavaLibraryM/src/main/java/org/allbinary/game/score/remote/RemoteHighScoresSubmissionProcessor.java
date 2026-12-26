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
package org.allbinary.game.score.remote;

import org.allbinary.game.GameInfoData;
import org.allbinary.game.configuration.GameConfigurationCentral;
import org.allbinary.game.score.HighScore;
import org.allbinary.graphics.displayable.DisplayInfoSingleton;
import org.allbinary.logic.communication.log.LogUtil;
import org.allbinary.logic.communication.xmlrpc.XmlRpcAbeClient;
import org.allbinary.logic.java.bool.BooleanFactory;
import org.allbinary.logic.system.security.crypt.jcehelper.NoCrypt;
import org.allbinary.logic.system.security.licensing.AbeClientInformationInterface;
import org.allbinary.string.CommonStrings;
import org.allbinary.thread.SynchObject;
import org.allbinary.util.ABHashtable;
import org.allbinary.util.HashtableUtil;

public class RemoteHighScoresSubmissionProcessor
        implements RemoteHighScoresSubmissionProcessorInterface
{
    private final SynchObject lockObject = new SynchObject();

    protected final LogUtil logUtil = LogUtil.getInstance();

    protected final CommonStrings commonStrings = CommonStrings.getInstance();
    
    private final NoCrypt noCrypt = new NoCrypt();
    
    public RemoteHighScoresSubmissionProcessor()
    {
    }

    //String customerUserName, 
    public void process(final RemoteHighScores remoteHighScores, final AbeClientInformationInterface abeClientInformation, final HighScore highScore)
    {
        synchronized (this.lockObject) {
        try
        {
            this.logUtil.putF("Begin Remote HighScores Submission", this, this.commonStrings.PROCESS);

            final GameInfoData gameInfoData = GameInfoData.getInstance();
            
            final ABHashtable<Object, Object> hashtable = abeClientInformation.toHashtable();

            //hashtable.put(RemoteHighScoresData.getInstance().GAME_INFO, highScore.getGameInfo().toString());

            HashtableUtil.getInstance().putAll(highScore.getGameInfo().toHashtable(), hashtable);
            //hashtable.putAll(highScore.getGameInfo().toHashtable());

            hashtable.put(RemoteHighScoresData.getInstance().CUSTOMER_USER_NAME, "None");
            hashtable.put(RemoteHighScoresData.getInstance().DISPLAY_NAME, highScore.getName());

            hashtable.put(
                    gameInfoData.SOFTWARE_INFORMATION, 
                    remoteHighScores.getSoftwareInformation().toString());

            hashtable.put(
                    remoteHighScores.ASCENDING, 
                    remoteHighScores.getAscending().toString());
            
            final DisplayInfoSingleton displayInfoSingleton = DisplayInfoSingleton.getInstance();
            
            hashtable.put(
                    displayInfoSingleton.ORIENTATION,
                    BooleanFactory.getInstance().toStringb(displayInfoSingleton.isPortrait()));
            
            hashtable.put(
                    RemoteHighScoresData.getInstance().GAME_CONFIGURATION, 
                    GameConfigurationCentral.getInstance().toString());

            //hashtable.put(RemoteHighScoresData.getInstance().SCORE, new Long(highScore.getScore()).toString());
            hashtable.put(RemoteHighScoresData.getInstance().SCORE, Long.toString(highScore.getScore()));
            
            if (XmlRpcAbeClient.isOnline)
            {
                final ABHashtable<Object, Object>resultHashtable = (ABHashtable<Object, Object>) new XmlRpcRemoteHighScoresClient(
                        abeClientInformation, "highscoresubmissionservicessl.php",
                        "HighScoreSubmissionService.process").get(hashtable, this.noCrypt);

                remoteHighScores.update(resultHashtable);
            }
        }
        catch (Exception e)
        {
            this.logUtil.put(this.commonStrings.EXCEPTION, this, this.commonStrings.PROCESS, e);
        }
        }
    }
}
