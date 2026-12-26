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
package org.allbinary.animation.image;

import android.graphics.Matrix;

import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;

import org.allbinary.animation.AnimationBehavior;
import org.allbinary.graphics.color.BasicColor;
import org.allbinary.math.AngleInfo;
import org.allbinary.media.image.AndroidImageUtil;
import org.allbinary.media.image.ImageModifierUtil;
import org.allbinary.thread.SynchObject;

public class AllBinaryFlickerAndroidImageRotationAnimation 
extends ImageBaseRotationAnimation
{
    private final SynchObject lockObject = new SynchObject();

    //protected final LogUtil logUtil = LogUtil.getInstance();

    private final ImageModifierUtil imageModifierUtil = ImageModifierUtil.getInstanceOrCreate();
    private final AndroidImageUtil androidImageUtil = AndroidImageUtil.getInstance();
    
    private final Matrix matrix = new Matrix();

    //private final int width;
    //private final int height;

    private final int halfWidth;
    private final int halfHeight;
    
    private final short increment;
    
    private final Image originalImage;
    
    //protected
    public AllBinaryFlickerAndroidImageRotationAnimation(
            final Image originalImage, final Image image,
            final AngleInfo angleInfo, final short totalAngle, 
            final AnimationBehavior animationBehavior) throws Exception
    {
        super(image, angleInfo, totalAngle, animationBehavior);

        this.originalImage = originalImage;

        //this.width = image.getWidth();
        //this.height = image.getHeight();
        
        this.halfWidth = (image.getWidth() >> 1);
        this.halfHeight = (image.getHeight() >> 1);
        
        this.increment = (short) (this.angleInfo.getAngleIncrementInfo().getAngleIncrement());
        
        //this.logUtil.putF(this.toString(), this, this.commonStrings.CONSTRUCTOR);
    }
    
    private int paintedFrame;
    private boolean paintChanged;

    @Override
    public void setBasicColorP(final BasicColor basicColor) {
        synchronized (this.lockObject) {
        if (this.getBasicColorP() == null || this.getBasicColorP().intValue() != basicColor.intValue()) {
            this.imageModifierUtil.setColor(this.originalImage, this.getImage(), 0, basicColor);
            this.paintChanged = true;
        }
        super.setBasicColorP(basicColor);
        }
    }

    @Override
    public void changeBasicColor(final BasicColor basicColor) {
        this.setBasicColorP(basicColor);
    }

    @Override
    public void setAlpha(final int alpha) {
        synchronized (this.lockObject) {
        if (this.alphaP != alpha) {
            this.paintChanged = true;
        }
        super.setAlpha(alpha);
        this.imageModifierUtil.setAlpha(this.originalImage, this.getImage(), 0, this.alphaP);
        }
    }

    @Override
    public void nextRotation() {
        synchronized (this.lockObject) {
        super.nextRotation();
        }
    }

    @Override
    public void previousRotation() {
        synchronized (this.lockObject) {
        super.previousRotation();
        }
    }

    @Override
    public void setFrame(final int index) {
        synchronized (this.lockObject) {
        super.setFrame(index);
        }
    }

    @Override
    public void paintXY(final Graphics graphics, final int x, final int y) {
        synchronized (this.lockObject) {
        // Android can replay a recorded draw after paintXY returns. Only the
        // rendering thread may clear and redraw the bitmap handed to Canvas.
        final int frame = this.getFrame();
        if (this.paintChanged || frame != this.paintedFrame) {
            // AndroidImageUtil concatenates the transform onto the bitmap's canvas.
            // Apply the delta from the last painted frame, skipping intermediate ticks.
            this.matrix.setRotate((frame - this.paintedFrame) * this.increment, this.halfWidth, this.halfHeight);
            this.androidImageUtil.rotate(this.getImage(), this.originalImage, this.matrix, this.imageModifierUtil.paint);
            this.paintedFrame = frame;
            this.paintChanged = false;
        }
        super.paintXY(graphics, x, y);
        }
    }
    
}