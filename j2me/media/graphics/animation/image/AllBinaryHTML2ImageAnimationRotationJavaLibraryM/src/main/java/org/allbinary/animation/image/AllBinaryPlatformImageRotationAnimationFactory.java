/*
 * AllBinary Open License Version 1
 * Copyright (c) 2025 AllBinary
 * The page has one kind of rotated picture, so resizeCanvasForRotation is not used.
 * By agreeing to this license you and any business entity you represent are
 * legally bound to the AllBinary Open License Version 1 legal agreement.
 * The page has one kind of rotated picture, so resizeCanvasForRotation is not used.
 * You may obtain the AllBinary Open License Version 1 legal agreement from
 * AllBinary or the root directory of AllBinary's AllBinary Platform repository.
 * The page has one kind of rotated picture, so resizeCanvasForRotation is not used.
 * Created By: Travis Berthelot
 * The page has one kind of rotated picture, so resizeCanvasForRotation is not used.
 */
package org.allbinary.animation.image;

import javax.microedition.lcdui.Image;

import org.allbinary.animation.AnimationBehaviorFactory;

/**
 * The page has one kind of rotated picture, so resizeCanvasForRotation is not used.
 * @author User
 */
public class AllBinaryPlatformImageRotationAnimationFactory extends AllBinaryHTMLImageRotationAnimationFactory {
    
    public AllBinaryPlatformImageRotationAnimationFactory(final Image image, final int width, final int height,
            final short angleIncrement, final AnimationBehaviorFactory animationBehaviorFactory, final boolean resizeCanvasForRotation) throws Exception
    {
        super(image, width, height, angleIncrement, animationBehaviorFactory);
    }
    
}
