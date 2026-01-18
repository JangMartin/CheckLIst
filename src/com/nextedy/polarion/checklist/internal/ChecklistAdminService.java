// Decompiled by Jad v1.5.8g. Copyright 2001 Pavel Kouznetsov.
// Jad home page: http://www.kpdus.com/jad.html
// Decompiler options: packimports(3) 
// Source File Name:   ChecklistAdminService.java

package com.nextedy.polarion.checklist.internal;

import com.nextedy.polarion.checklist.ChecklistProduct;
import com.nextedy.polarion.commons.util.TemplateAdminService;

public class ChecklistAdminService extends TemplateAdminService
{

    public ChecklistAdminService()
    {
        super(ChecklistProduct.getInstance(), "checklist_template", "build/checklist/com.nextedy.polarion.checklist/template/checklist_template.zip");
    }
}
