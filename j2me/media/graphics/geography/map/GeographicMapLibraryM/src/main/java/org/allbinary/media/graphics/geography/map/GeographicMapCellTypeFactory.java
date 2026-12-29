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
package org.allbinary.media.graphics.geography.map;

import org.allbinary.logic.communication.log.LogUtil;

public class GeographicMapCellTypeFactory
{
    protected final LogUtil logUtil = LogUtil.getInstance();

    private static final GeographicMapCellTypeFactory instance = new GeographicMapCellTypeFactory();
    
    public static GeographicMapCellTypeFactory getInstance()
    {
        return GeographicMapCellTypeFactory.instance;
    }

    private GeographicMapCellType[] geographicMapCellTypeArray = new GeographicMapCellType[512];

    /** Terrain groups and map layers can intentionally share an existing tile ID. */
    public static GeographicMapCellType getOrCreate(final int type) {
        final GeographicMapCellTypeFactory registry = GeographicMapCellTypeFactory.getInstance();
        return registry.resolveType(type);
    }

    private GeographicMapCellType resolveType(final int type) {
        if (type < 0) { throw new IllegalArgumentException("Negative geographic cell type"); }
        final GeographicMapCellType[] previous = this.geographicMapCellTypeArray;
        if (type >= previous.length) {
            final GeographicMapCellType[] expanded = new GeographicMapCellType[Math.max(type + 1, previous.length * 2)];
            System.arraycopy(previous, 0, expanded, 0, previous.length);
            this.geographicMapCellTypeArray = expanded;
        }
        if (this.geographicMapCellTypeArray[type] == null) { return new GeographicMapCellType(type, 0); }
        return this.geographicMapCellTypeArray[type];
    }
        
    public GeographicMapCellType get(int type)
    {
        //final CommonStrings commonStrings = CommonStrings.getInstance();
        //this.logUtil.putF("type: " + Integer.toString(type), this, commonStrings.CONSTRUCTOR);
//        final GeographicMapCellType geographicMapCellType = geographicMapCellTypeArray[type];
//        if(geographicMapCellType == null) {
//            this.logUtil.putF("missing type: " + type, this, commonStrings.PROCESS);
//            throw new RuntimeException();
//        }
//        return geographicMapCellType;
        return this.geographicMapCellTypeArray[type];
    }

    public GeographicMapCellType[] getGeographicMapCellTypeArray()
    {
        return this.geographicMapCellTypeArray;
    }

    public int getStartType() {
        throw new RuntimeException();
    }

    public int getEndType() {
        throw new RuntimeException();
    }
    
    public int getEmptyType() {
        throw new RuntimeException();
    }

    public boolean isPath(GeographicMapCellType cellType) {
        throw new RuntimeException();
    }

}
