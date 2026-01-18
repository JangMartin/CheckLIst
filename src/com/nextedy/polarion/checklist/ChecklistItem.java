// Decompiled by Jad v1.5.8g. Copyright 2001 Pavel Kouznetsov.
// Jad home page: http://www.kpdus.com/jad.html
// Decompiler options: packimports(3) 
// Source File Name:   ChecklistItem.java

package com.nextedy.polarion.checklist;


// Referenced classes of package com.nextedy.polarion.checklist:
//            CheckItemResult

public class ChecklistItem
{

    public CheckItemResult getResult()
    {
        if(result == null)
            return CheckItemResult.NONE;
        else
            return result;
    }

    public void setResult(CheckItemResult result)
    {
        this.result = result;
    }

    public boolean isChecked()
    {
        return result != null && result.isChecked();
    }

    public void setChecked(boolean checked)
    {
        result = CheckItemResult.CHECKED;
    }

    public boolean isMandatory()
    {
        return mandatory;
    }

    public void setMandatory(boolean mandatory)
    {
        this.mandatory = mandatory;
    }

    public boolean isFromTemplate()
    {
        return fromTemplate;
    }

    public void setFromTemplate(boolean fromTemplate)
    {
        this.fromTemplate = fromTemplate;
    }

    public String getLabel()
    {
        return label;
    }

    public void setLabel(String label)
    {
        this.label = label;
    }

    public String getId()
    {
        return id;
    }

    public void setId(String id)
    {
        this.id = id;
    }

    public String getNote()
    {
        return note;
    }

    public void setNote(String note)
    {
        this.note = note;
    }

    public String getDescription()
    {
        return description;
    }

    public void setDescription(String description)
    {
        this.description = description;
    }

    public ChecklistItem()
    {
    }

    public ChecklistItem(String label)
    {
        this.label = label;
        id = label;
    }

    private CheckItemResult result;
    public boolean mandatory;
    public boolean fromTemplate;
    public String label;
    public String description;
    public String id;
    public String note;
}
