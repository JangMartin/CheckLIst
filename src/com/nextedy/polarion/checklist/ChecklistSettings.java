// Decompiled by Jad v1.5.8g. Copyright 2001 Pavel Kouznetsov.
// Jad home page: http://www.kpdus.com/jad.html
// Decompiler options: packimports(3) 
// Source File Name:   ChecklistSettings.java

package com.nextedy.polarion.checklist;

import com.nextedy.polarion.commons.util.Util;
import com.polarion.alm.tracker.model.IModule;
import java.util.Properties;

public class ChecklistSettings
{

    private ChecklistSettings(IModule document)
    {
        properties = Util.getContextProperties(document.getContextId());
        this.document = document;
    }

    public static ChecklistSettings getSettings(IModule document)
    {
        return new ChecklistSettings(document);
    }

    private String getBaselineBaseQuery()
    {
        String moduleQueryName = document.getModuleNameWithSpace();
        String query = (new StringBuilder("project.id:(")).append(document.getProjectId()).append(") AND type:").append(getBaselineItemType()).append("  AND document.KEY:\"").append(moduleQueryName).append("\"").toString();
        return query;
    }

    public String getBaselineItemQuery(String revision)
    {
        return (new StringBuilder(String.valueOf(getBaselineBaseQuery()))).append(" AND ").append(getBaselineItemBaselineField()).append(":").append(revision).toString();
    }

    public String getBaselineItemsQuery()
    {
        return (new StringBuilder(String.valueOf(getBaselineBaseQuery()))).append(" AND HAS_VALUE:").append(getBaselineItemBaselineField()).toString();
    }

    public String getBaselineItemType()
    {
        return properties.getProperty("nextedy.checklist.baselines.itemType", "btask");
    }

    public String getBaselineItemBaselineField()
    {
        return properties.getProperty("nextedy.checklist.baselines.baselineField", "baseline");
    }

    private Properties properties;
    private IModule document;
}
