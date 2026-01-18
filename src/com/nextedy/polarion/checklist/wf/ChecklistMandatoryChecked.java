// Decompiled by Jad v1.5.8g. Copyright 2001 Pavel Kouznetsov.
// Jad home page: http://www.kpdus.com/jad.html
// Decompiler options: packimports(3) 
// Source File Name:   ChecklistMandatoryChecked.java

package com.nextedy.polarion.checklist.wf;

import com.nextedy.polarion.checklist.*;
import com.polarion.alm.tracker.model.*;
import com.polarion.alm.tracker.workflow.*;
import com.polarion.platform.core.IPlatform;
import com.polarion.platform.core.PlatformContext;
import com.polarion.subterra.base.data.model.ICustomField;

public class ChecklistMandatoryChecked
    implements IWorkflowCondition
{

    public ChecklistMandatoryChecked()
    {
    }

    public boolean passesCondition(ICallContext context, IArguments arguments)
    {
        String checklist = arguments.getAsString("checklist");
        if(checklist == null)
            throw new RuntimeException("checklist attribute missing for wf condition: ChecklistMandatoryChecked ");
        IWorkflowObject workflowObject = context.getTarget();
        if(workflowObject instanceof IWorkItem)
        {
            IWorkItem wi = (IWorkItem)workflowObject;
            String fields[] = checklist.split(",");
            for(int i = 0; i < fields.length; i++)
            {
                Checklist ch = checklistService.parse(wi, fields[i]);
                if(!ch.isMandatoryChecked() || checklistService.getChecklistConf(wi, fields[i]).allMandatory && !ch.isAllChecked())
                    return false;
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
                    return false;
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
                    return false;
            }

        }
        return true;
    }

    public String passesConditionWithFailureMessage(ICallContext context, IArguments arguments)
    {
        String checklist = arguments.getAsString("checklist");
        if(checklist == null)
            throw new RuntimeException("checklist attribute missing for wf condition: ChecklistMandatoryChecked ");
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
                    return (new StringBuilder("Mandatory items in checklist [")).append(name).append("] are not checked.").toString();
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
                    return (new StringBuilder("Mandatory items in checklist [")).append(name).append("] are not checked.").toString();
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
                    return (new StringBuilder("Mandatory items in checklist [")).append(name).append("] are not checked.").toString();
                }
            }

        }
        return null;
    }

    private static IChecklistService checklistService = (IChecklistService)PlatformContext.getPlatform().lookupService(com/nextedy/polarion/checklist/IChecklistService);

}
