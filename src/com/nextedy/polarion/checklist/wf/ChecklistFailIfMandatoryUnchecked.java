// Decompiled by Jad v1.5.8g. Copyright 2001 Pavel Kouznetsov.
// Jad home page: http://www.kpdus.com/jad.html
// Decompiler options: packimports(3) 
// Source File Name:   ChecklistFailIfMandatoryUnchecked.java

package com.nextedy.polarion.checklist.wf;

import com.nextedy.polarion.checklist.*;
import com.polarion.alm.tracker.model.*;
import com.polarion.alm.tracker.workflow.*;
import com.polarion.core.util.exceptions.UserFriendlyRuntimeException;
import com.polarion.platform.core.IPlatform;
import com.polarion.platform.core.PlatformContext;
import com.polarion.subterra.base.data.model.ICustomField;

public class ChecklistFailIfMandatoryUnchecked
    implements IFunction
{

    public ChecklistFailIfMandatoryUnchecked()
    {
    }

    public void execute(ICallContext context, IArguments arguments)
    {
        String checklist = arguments.getAsString("checklist");
        if(checklist == null)
            throw new RuntimeException("checklist attribute missing for wf function: ChecklistFailIfMandatoryUnchecked ");
        IWorkflowObject workflowObject = context.getTarget();
        if(workflowObject instanceof IWorkItem)
        {
            IWorkItem wi = (IWorkItem)workflowObject;
            String fields[] = checklist.split(",");
            for(int i = 0; i < fields.length; i++)
            {
                Checklist ch = checklistService.parse(wi, fields[i]);
                if(!ch.isMandatoryChecked() || checklistService.getChecklistConf(wi, fields[i]).allMandatory && !ch.isAllChecked())
                {
                    ICustomField cf = wi.getCustomFieldPrototype(fields[i]);
                    String name = cf.getName();
                    throw new UserFriendlyRuntimeException((new StringBuilder("Mandatory items in checklist [")).append(name).append("] are NOT checked.").toString());
                }
            }

        }
        if(workflowObject instanceof IModule)
        {
            IModule module = (IModule)workflowObject;
            String fields[] = checklist.split(",");
            for(int i = 0; i < fields.length; i++)
            {
                Checklist ch = checklistService.parse(module, fields[i]);
                if(!ch.isMandatoryChecked() || checklistService.getChecklistConf(module, fields[i]).allMandatory && !ch.isAllChecked())
                {
                    ICustomField cf = module.getCustomFieldPrototype(fields[i]);
                    String name = cf.getName();
                    throw new UserFriendlyRuntimeException((new StringBuilder("Mandatory items in checklist [")).append(name).append("] are NOT checked.").toString());
                }
            }

        }
        if(workflowObject instanceof ITestRun)
        {
            ITestRun module = (ITestRun)workflowObject;
            String fields[] = checklist.split(",");
            for(int i = 0; i < fields.length; i++)
            {
                Checklist ch = checklistService.parse(module, fields[i]);
                if(!ch.isMandatoryChecked() || checklistService.getChecklistConf(module, fields[i]).allMandatory && !ch.isAllChecked())
                {
                    ICustomField cf = module.getCustomFieldPrototype(fields[i]);
                    String name = cf.getName();
                    throw new UserFriendlyRuntimeException((new StringBuilder("Mandatory items in checklist [")).append(name).append("] are NOT checked.").toString());
                }
            }

        }
    }

    private static IChecklistService checklistService = (IChecklistService)PlatformContext.getPlatform().lookupService(com/nextedy/polarion/checklist/IChecklistService);

}
