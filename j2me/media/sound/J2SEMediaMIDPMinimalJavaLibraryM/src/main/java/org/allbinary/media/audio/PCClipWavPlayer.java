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
import org.allbinary.thread.ARunnable;


import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import javax.sound.sampled.AudioFormat;
import javax.microedition.media.control.RateControl;

import javax.microedition.media.Control;

import javax.microedition.media.MediaException;
import javax.microedition.media.Player;
import javax.microedition.media.PlayerListener;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.BooleanControl;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineEvent;
import javax.sound.sampled.LineListener;

import org.allbinary.logic.NullUtil;
import org.allbinary.logic.communication.log.LogUtil;
import org.allbinary.logic.communication.log.PreLogUtil;
import org.allbinary.logic.string.StringUtil;
import org.allbinary.thread.MusicThreadPool;

public class PCClipWavPlayer extends BasicPlayer implements LineListener, RateControl
{
    protected final LogUtil logUtil = LogUtil.getInstance();

    private volatile Clip clip = new NullClip();
    private AudioFormat sourceFormat = NullAudioFormat.NULL_AUDIO_FORMAT;
    private byte[] samples = NullUtil.getInstance().NULL_BYTE_ARRAY;
    private static final int NORMAL_RATE = 100000;
    private int rate = PCClipWavPlayer.NORMAL_RATE;
    private long nextStartMicros;
    private long request;

    @Override
    public long getMediaTime() {
        synchronized (this.lockObject) {
        final long position = this.clip.getMicrosecondPosition();
        final long duration = this.clip.getMicrosecondLength();
        final long offset = this.getLoopCount() < 0 && duration > 0 ? position % duration : position;
        return Math.round(offset * (double) this.rate / PCClipWavPlayer.NORMAL_RATE);
        }
    }

    @Override
    public long setMediaTime(final long micros) throws MediaException {
        synchronized (this.lockObject) {
        final long position = Math.max(0L, Math.min(Math.round(micros * (double) PCClipWavPlayer.NORMAL_RATE / this.rate), this.clip.getMicrosecondLength()));
        this.clip.setMicrosecondPosition(position);
        if (!this.clip.isRunning()) {
            this.nextStartMicros = position;
        }
        return this.getMediaTime();
        }
    }

    public PCClipWavPlayer(final InputStream inputStream) {
        try (final AudioInputStream audio = AudioSystem.getAudioInputStream(inputStream)) {
            this.sourceFormat = audio.getFormat();
            final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            final byte[] buffer = new byte[8192];
            int count;
            while ((count = audio.read(buffer)) != -1) { bytes.write(buffer, 0, count); }
            this.samples = bytes.toByteArray();
            this.clip = this.open(PCClipWavPlayer.NORMAL_RATE);
        } catch (final Exception failure) {
            this.logUtil.put(this.commonStrings.EXCEPTION, this, this.commonStrings.CONSTRUCTOR, failure);
        }
    }

    // MMAPI expresses playback rate as a fraction of 100000. A DirectClip
    // usually lacks SAMPLE_RATE, so resample the original PCM for that rate.
    private Clip open(final int newRate) throws Exception {
        final float frequency = this.sourceFormat.getSampleRate() * newRate / PCClipWavPlayer.NORMAL_RATE;
        final AudioFormat playback = new AudioFormat(this.sourceFormat.getEncoding(), frequency,
                this.sourceFormat.getSampleSizeInBits(), this.sourceFormat.getChannels(),
                this.sourceFormat.getFrameSize(), frequency, this.sourceFormat.isBigEndian());
        final AudioInputStream raw = new AudioInputStream(new ByteArrayInputStream(this.samples), playback,
                this.samples.length / playback.getFrameSize());
        // Java Sound only exposes stereo balance on two-channel clips.
        final AudioFormat output = this.sourceFormat.getChannels() == 1 && this.sourceFormat.getSampleSizeInBits() == 16
                ? new AudioFormat(this.sourceFormat.getEncoding(), this.sourceFormat.getSampleRate(), 16, 2, 4,
                        this.sourceFormat.getFrameRate(), this.sourceFormat.isBigEndian()) : this.sourceFormat;
        final Clip opened = AudioSystem.getClip();
        try (final AudioInputStream stream = newRate == PCClipWavPlayer.NORMAL_RATE && output == this.sourceFormat ? raw :
                AudioSystem.getAudioInputStream(output, raw)) {
            opened.open(stream);
            if (Boolean.getBoolean("allbinary.test.mute")) {
                // Mute at the device, leaving measured volume and playback position intact.
                if (!opened.isControlSupported(BooleanControl.Type.MUTE)) {
                    throw new IllegalStateException("The test requires a mute-capable mixer");
                }
                ((BooleanControl)opened.getControl(BooleanControl.Type.MUTE)).setValue(true);
            }
            opened.addLineListener(this);
            return opened;
        } catch (final Exception failure) {
            opened.close();
            throw failure;
        }
    }

    @Override
    public int getRate() { synchronized (this.lockObject) { return this.rate; } }

    @Override
    public int getMinRate() { return PCClipWavPlayer.NORMAL_RATE / 2; }

    @Override
    public int getMaxRate() { return PCClipWavPlayer.NORMAL_RATE * 4; }

    @Override
    public int setRate(final int requested) {
        synchronized (this.lockObject) {
        final int next = Math.min(this.getMaxRate(), Math.max(this.getMinRate(), requested));
        if (next == this.rate || !this.clip.isOpen()) { return this.rate; }
        try {
            final Clip replacement = this.open(next);
            final Clip previous = this.clip;
            final float volume = this.getVolume();
            final boolean active = previous.isRunning();
            final long position = this.getMediaTime();
            previous.removeLineListener(this);
            previous.stop();
            this.clip = replacement;
            this.rate = next;
            previous.close();
            this.setVolumeF(Math.min(1f, volume));
            this.setMediaTime(position);
            if (active) {
                this.nextStartMicros = 0;
                replacement.loop(this.clipRepeatCount());
                replacement.start();
            }
        } catch (final Exception failure) {
            this.logUtil.put(this.commonStrings.EXCEPTION, this, this.commonStrings.PROCESS, failure);
        }
        return this.rate;
        }
    }

    @Override
    public void close() {
        synchronized (this.lockObject) {
        this.request++;
        this.clip.removeLineListener(this);
        this.clip.stop();
        this.clip.close();
        this.samples = NullUtil.getInstance().NULL_BYTE_ARRAY;
        this.setState(Player.CLOSED);
        }
    }

    @Override
    public String getContentType()
    {
        return StringUtil.getInstance().EMPTY_STRING;
    }

    @Override
    public void start() throws MediaException
    {
        synchronized (this.lockObject) {
        // The request is visible to a same-frame channel query before the worker runs.
        this.setState(Player.STARTED);
        final long token = ++this.request;
        MusicThreadPool.getInstance().runTask(new ARunnable() {
            @Override
            public void run() {
                try {
                    PCClipWavPlayer.this.start2(token);
                } catch (Exception e) {
                    PreLogUtil.putOE(commonStrings.EXCEPTION, this, commonStrings.PROCESS, e);
                }
            }
        }
        );
        }
    }

    private int clipRepeatCount() {
        // MMAPI counts total plays. Java Sound counts repeats after the first play.
        final int count = this.getLoopCount();
        return count < 0 ? Clip.LOOP_CONTINUOUSLY : Math.max(0, count - 1);
    }

    private void start2(final long token) throws Exception {
        synchronized (this.lockObject) {
        if (token != this.request || this.getState() == Player.CLOSED) { return; }
        this.clip.setMicrosecondPosition(this.nextStartMicros);
        this.nextStartMicros = 0;
        this.clip.loop(this.clipRepeatCount());
        this.clip.start();
        super.start();
        }
    }

    @Override
    public void stop() throws MediaException {
        synchronized (this.lockObject) {
        this.request++;
        this.clip.stop();
        super.stop();
        }
    }

    @Override
    public Control getControl(final String controlType) {
        if ("RateControl".equals(controlType) || "javax.microedition.media.control.RateControl".equals(controlType)) {
            return this;
        }
        return new NullControl();
    }

    @Override
    public Control[] getControls()
    {
        return new Control[] {this};
    }

    @Override
    public void setVolume(final int leftVolume, final int rightVolume) {
        final int louder = Math.max(leftVolume,rightVolume);
        this.setVolumeF(louder / 100.0f);
        if (this.clip.isControlSupported(FloatControl.Type.BALANCE)) {
            final FloatControl balance = (FloatControl)this.clip.getControl(FloatControl.Type.BALANCE);
            balance.setValue(louder == 0 ? 0 : (rightVolume - leftVolume) / (float)louder);
        }
    }

    private float getVolume() {
        final FloatControl masterGainFloatControl = (FloatControl) this.clip.getControl(FloatControl.Type.MASTER_GAIN);
        return (float) Math.pow(10f, masterGainFloatControl.getValue() / 20f);
    }

    private void setVolumeF(final float volume) {
        if (volume < 0f || volume > 1f) {
            throw new IllegalArgumentException("Volume: " + volume);
        }
        final FloatControl masterGainFloatControl = (FloatControl) this.clip.getControl(FloatControl.Type.MASTER_GAIN);
        final float gain = volume == 0 ? masterGainFloatControl.getMinimum() : 20f * (float) Math.log10(volume);
        masterGainFloatControl.setValue(Math.max(masterGainFloatControl.getMinimum(), Math.min(gain, masterGainFloatControl.getMaximum())));
    }

    @Override
    public long getDuration() {
        return this.clip.getMicrosecondLength() / 1000;
    }

    @Override
    public void update(final LineEvent event)
    {
        synchronized (this.lockObject) {
        if (event.getLine() != this.clip || this.getState() == Player.CLOSED) { return; }
        //this.logUtil.putF("LineEvent: " + event.getType(), this, "update");
        if (event.getType().equals(LineEvent.Type.STOP))
        {
            if (this.clip.isRunning() || this.clip.getFramePosition() < this.clip.getFrameLength()) {
                return;
            }
            this.setState(Player.PREFETCHED);

            final int size = this.listenersList.size();
            for (int index = 0; index < size; index++)
            {
                final PlayerListener listener = (PlayerListener) this.listenersList.get(index);
                listener.playerUpdate(this, PlayerListener.END_OF_MEDIA, null);
            }

        }
        }
    }
}
