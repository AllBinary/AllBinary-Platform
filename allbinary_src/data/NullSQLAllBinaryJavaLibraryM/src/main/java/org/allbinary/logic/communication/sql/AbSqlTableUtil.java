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
package org.allbinary.logic.communication.sql;

import org.allbinary.business.installer.Portion;
import org.allbinary.logic.string.StringMaker;
import org.allbinary.logic.string.StringUtil;
import org.allbinary.string.CommonSeps;
import org.allbinary.string.CommonStrings;

public class AbSqlTableUtil
{
    private final Object lockObject = new Object();

    private static final AbSqlTableUtil instance = new AbSqlTableUtil();

    /**
     * @return the instance
     */
    public static AbSqlTableUtil getInstance()
    {
        return AbSqlTableUtil.instance;
    }
    
    private final String TABLE_LABEL = "Table: ";

    protected final StringUtil stringUtil = StringUtil.getInstance();
    protected final CommonStrings commonStrings = CommonStrings.getInstance();
    protected final CommonSeps commonSeps = CommonSeps.getInstance();
    protected final SqlStrings sqlStrings = SqlStrings.getInstance();
    
    //This is not good for large data
    public String backupTable(AbSqlTable abSqlTable)
    {
        synchronized (this.lockObject) {
        final String tableName = abSqlTable.getTableName();
        return this.TABLE_LABEL + tableName + " Backup Failed";
        }
    }

    public String restoreTable(AbSqlTable abSqlTable, Portion portion)
    {
        synchronized (this.lockObject) {
        final String tableName = abSqlTable.getTableName();

        final StringMaker stringBuffer = new StringMaker();

        stringBuffer.append(this.TABLE_LABEL);
        stringBuffer.append(tableName);
        stringBuffer.append(" Restoration Failed");

        return stringBuffer.toString();
        }
    }
}
