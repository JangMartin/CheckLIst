// Decompiled by Jad v1.5.8g. Copyright 2001 Pavel Kouznetsov.
// Jad home page: http://www.kpdus.com/jad.html
// Decompiler options: packimports(3) 
// Source File Name:   Baseline.java

package com.nextedy.polarion.checklist.baselines;

import com.nextedy.polarion.commons.model.ObjectID;

public class Baseline
{

    public Baseline()
    {
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public String getId()
    {
        return id;
    }

    public void setId(String id)
    {
        this.id = id;
    }

    public String getLabel()
    {
        return label;
    }

    public void setLabel(String label)
    {
        this.label = label;
    }

    public String getDate()
    {
        return date;
    }

    public void setDate(String date)
    {
        this.date = date;
    }

    public String getUrl()
    {
        return url;
    }

    public void setUrl(String url)
    {
        this.url = url;
    }

    public ObjectID getWorkitemId()
    {
        return workitemId;
    }

    public void setWorkitemId(ObjectID workitemId)
    {
        this.workitemId = workitemId;
    }

    public String getItemLabel()
    {
        return itemLabel;
    }

    public void setItemLabel(String itemLabel)
    {
        this.itemLabel = itemLabel;
    }

    private String id;
    private String label;
    private String itemLabel;
    private String date;
    private String url;
    private String status;
    private ObjectID workitemId;
}
