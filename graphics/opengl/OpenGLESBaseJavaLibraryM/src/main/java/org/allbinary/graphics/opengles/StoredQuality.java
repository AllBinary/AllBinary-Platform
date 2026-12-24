/*
 * AllBinary Open License Version 1
 * Copyright (c) 2026 AllBinary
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
package org.allbinary.graphics.opengles;

import javax.microedition.rms.RecordStore;

import org.allbinary.logic.communication.log.LogUtil;
import org.allbinary.string.CommonStrings;

/**
 * Adaptive quality that remembers its level in a record store for the next start.
 */
public class StoredQuality extends BaseAdaptiveQuality
{
    private final LogUtil logUtil = LogUtil.getInstance();
    private final CommonStrings commonStrings = CommonStrings.getInstance();

    private final String store;
    private int recordId;

    protected StoredQuality(final BaseRenderQualitySource scene, final String tag, final String store)
    {
        super(scene, tag);
        this.store = store;
        this.restore(this.load());
        this.start(FrameQuality.ULTRA);
    }

    private int load()
    {
        try
        {
            final RecordStore recordStore = RecordStore.openRecordStore(this.store, true);
            try
            {
                if (recordStore.getNumRecords() > 0)
                {
                    this.recordId = 1;
                    //Android has only this way to read a record
                    final byte[] bytes = new byte[Math.max(1, recordStore.getRecordSize(this.recordId))];
                    if (recordStore.getRecord(this.recordId, bytes, 0) == 1)
                    {
                        return bytes[0];
                    }
                }
            }
            finally
            {
                recordStore.closeRecordStore();
            }
        }
        catch (Exception e)
        {
            this.logUtil.put(this.commonStrings.EXCEPTION, this, this.commonStrings.LOAD, e);
        }
        return -1;
    }

    @Override
    protected void save(final int level)
    {
        try
        {
            final RecordStore recordStore = RecordStore.openRecordStore(this.store, true);
            try
            {
                final byte[] bytes = {(byte) level};
                if (this.recordId == 0)
                {
                    this.recordId = recordStore.addRecord(bytes, 0, bytes.length);
                }
                else
                {
                    recordStore.setRecord(this.recordId, bytes, 0, bytes.length);
                }
            }
            finally
            {
                recordStore.closeRecordStore();
            }
        }
        catch (Exception e)
        {
            this.logUtil.put(this.commonStrings.EXCEPTION, this, this.commonStrings.SAVE, e);
        }
    }
}
