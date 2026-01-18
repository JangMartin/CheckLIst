// Decompiled by Jad v1.5.8g. Copyright 2001 Pavel Kouznetsov.
// Jad home page: http://www.kpdus.com/jad.html
// Decompiler options: packimports(3) 
// Source File Name:   ChecklistUncheckAll.java

package com.nextedy.polarion.checklist.wf;

import com.nextedy.polarion.checklist.Checklist;
import com.nextedy.polarion.checklist.IChecklistService;
import com.polarion.alm.tracker.model.*;
import com.polarion.alm.tracker.workflow.*;
import com.polarion.platform.core.IPlatform;
import com.polarion.platform.core.PlatformContext;

public class ChecklistUncheckAll
    implements IFunction
{

    public ChecklistUncheckAll()
    {
    }

    public void execute(ICallContext context, IArguments arguments)
    {
        String chlField = arguments.getAsString("checklist");
        if(chlField == null)
            throw new RuntimeException("checklist attribute missing for wf function: ChecklistUncheckAll ");
        IWorkflowObject workflowObject = context.getTarget();
        if(workflowObject instanceof IWorkItem)
        {
            IWorkItem wi = (IWorkItem)workflowObject;
            String fields[] = chlField.split(",");
            for(int i = 0; i < fields.length; i++)
            {
                Checklist chl = checklistService.parse(wi, fields[i]);
                chl.uncheckAll();
                checklistService.store(chl, wi, fields[i]);
            }

        }
        if(workflowObject instanceof IModule)
        {
            IModule module = (IModule)workflowObject;
            String fields[] = chlField.split(",");
            for(int i = 0; i < fields.length; i++)
            {
                Checklist chl = checklistService.parse(module, fields[i]);
                chl.uncheckAll();
                checklistService.store(chl, module, fields[i]);
            }

        }
        if(workflowObject instanceof ITestRun)
        {
            ITestRun module = (ITestRun)workflowObject;
            String fields[] = chlField.split(",");
            for(int i = 0; i < fields.length; i++)
            {
                Checklist chl = checklistService.parse(module, fields[i]);
                chl.uncheckAll();
                checklistService.store(chl, module, fields[i]);
            }

        }
    }

    private static IChecklistService checklistService = (IChecklistService)PlatformContext.getPlatform().lookupService(com/nextedy/polarion/checklist/IChecklistService);

}
