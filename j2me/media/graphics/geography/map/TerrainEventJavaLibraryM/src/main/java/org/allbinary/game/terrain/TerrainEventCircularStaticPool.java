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
package org.allbinary.game.terrain;

import org.allbinary.logic.util.event.AllBinaryEventCircularPool;

public class TerrainEventCircularStaticPool
{
    private final Object lockObject = new Object();

    private static final TerrainEventCircularStaticPool instance = new TerrainEventCircularStaticPool();

    public static TerrainEventCircularStaticPool getInstance()
    {
        return TerrainEventCircularStaticPool.instance;
    }

    private AllBinaryEventCircularPool EVENT_POOL = new AllBinaryEventCircularPool(20);
    
    public void init()
    {
        this.EVENT_POOL.initAllBinaryEventCircularPool(new TerrainEventFactory());
    }
    
    public TerrainEvent getNext(BasicTerrainInfo basicTerrainInfo)
          throws Exception
    {
    	synchronized (this.lockObject) {
    	TerrainEvent trackingEvent = (TerrainEvent) this.EVENT_POOL.getNextInstance();
    	trackingEvent.setBasicTerrainInfoForCircularStaticPool(basicTerrainInfo);

        return trackingEvent;
    	}
    }       
}
