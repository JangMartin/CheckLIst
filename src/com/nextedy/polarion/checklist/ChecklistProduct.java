// Decompiled by Jad v1.5.8g. Copyright 2001 Pavel Kouznetsov.
// Jad home page: http://www.kpdus.com/jad.html
// Decompiler options: packimports(3) 
// Source File Name:   ChecklistProduct.java

package com.nextedy.polarion.checklist;

import com.nextedy.polarion.checklist.internal.ChecklistSetupService;
import com.nextedy.polarion.commons.*;

public class ChecklistProduct extends BaseNextedyProduct
{

    public ChecklistProduct()
    {
        super(METADATA, "checklist_template");
    }

    public static ChecklistProduct getInstance()
    {
        return product;
    }

    public ITemplateService getTemplateService()
    {
        return ChecklistSetupService.getInstance();
    }

    public static final com.nextedy.polarion.commons.ProductMetadataRegistry.IProductMetadata METADATA = new com.nextedy.polarion.commons.ProductMetadataRegistry.ChecklistMetadata();
    public static final String TEMPLATE_NAME = "checklist_template";
    private static ChecklistProduct product = new ChecklistProduct();

}
