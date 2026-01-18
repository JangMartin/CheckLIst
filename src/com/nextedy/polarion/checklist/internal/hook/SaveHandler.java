// Decompiled by Jad v1.5.8g. Copyright 2001 Pavel Kouznetsov.
// Jad home page: http://www.kpdus.com/jad.html
// Decompiler options: packimports(3) 
// Source File Name:   SaveHandler.java

package com.nextedy.polarion.checklist.internal.hook;

import com.nextedy.polarion.checklist.Checklist;
import com.nextedy.polarion.checklist.IChecklistService;
import com.nextedy.polarion.commons.util.LogFactory;
import com.polarion.alm.tracker.ITrackerService;
import com.polarion.alm.tracker.model.ITypeOpt;
import com.polarion.alm.tracker.model.IWorkItem;
import com.polarion.core.util.logging.Logger;
import com.polarion.platform.core.IPlatform;
import com.polarion.platform.core.PlatformContext;
import com.polarion.platform.persistence.IDataService;
import java.lang.reflect.*;

public class SaveHandler
    implements InvocationHandler
{

    public SaveHandler(IDataService ds)
    {
        this.ds = ds;
        enabled = !Boolean.getBoolean("nextedy.checklist.disable.hook");
    }

    public Object invoke(Object proxy, Method method, Object args[])
        throws Throwable
    {
        if(enabled && method.getName().equals("save") && args.length == 1 && (args[0] instanceof IWorkItem))
            return saveWorkItem((IWorkItem)args[0]);
        else
            return invokeDelegate(ds, method, args);
    }

    private void resetChecklistOnTypeChange(IWorkItem wi)
    {
        if(!wi.isPersisted())
            return;
        if(wi.getType() == null)
            return;
        String checklistIds[] = checklistService.getChecklistsIdsForTypeChanges(wi);
        if(checklistIds.length == 0)
            return;
        boolean skip = true;
        for(int i = 0; i < checklistIds.length; i++)
        {
            Object val = wi.getValue(checklistIds[i]);
            if(val == null)
                continue;
            skip = false;
            break;
        }

        if(skip)
            return;
        IWorkItem prevSaved = wi.getTrackerService().getWorkItemWithRevision(wi.getProjectId(), wi.getId(), wi.getDataRevision());
        if(prevSaved.isUnresolvable())
            return;
        if(prevSaved.getType() == null)
            return;
        if(prevSaved.getType().getId().equals(wi.getType().getId()))
            return;
        for(int i = 0; i < checklistIds.length; i++)
        {
            Object val = wi.getValue(checklistIds[i]);
            if(val != null)
            {
                LOG.info((new StringBuilder("Workitem Type Change identified, and checklist shall be reset:")).append(wi.getId()).append(" checklist:").append(checklistIds[i]).toString());
                wi.setValue(checklistIds[i], null);
                checklistService.reset(wi, checklistIds[i]);
            }
        }

    }

    private Object saveWorkItem(IWorkItem wi)
    {
        try
        {
            resetChecklistOnTypeChange(wi);
            String checklistIds[] = checklistService.getChecklistsIdsForSummary(wi);
            for(int i = 0; i < checklistIds.length; i++)
            {
                String id = checklistIds[i];
                if(id != null && id.trim().length() != 0)
                {
                    Checklist chl = checklistService.parse(wi, id);
                    wi.setValue((new StringBuilder(String.valueOf(checklistIds[i]))).append("_summary").toString(), chl.getSummaryText());
                }
            }

            break MISSING_BLOCK_LABEL_169;
        }
        catch(RuntimeException e)
        {
            LOG.error((new StringBuilder("Cannot process checklists:")).append(e.getLocalizedMessage()).toString(), e);
        }
        try
        {
            ds.save(wi);
        }
        catch(Throwable e)
        {
            throw e;
        }
        break MISSING_BLOCK_LABEL_187;
        Exception exception;
        exception;
        try
        {
            ds.save(wi);
        }
        catch(Throwable e)
        {
            throw e;
        }
        throw exception;
        try
        {
            ds.save(wi);
        }
        catch(Throwable e)
        {
            throw e;
        }
        return null;
    }

    private Object invokeDelegate(IDataService rcs, Method method, Object args[])
        throws IllegalAccessException, Throwable
    {
        try
        {
            return method.invoke(rcs, args);
        }
        catch(IllegalArgumentException e)
        {
            throw e;
        }
        catch(IllegalAccessException e)
        {
            throw e;
        }
        catch(InvocationTargetException e)
        {
            throw e.getCause();
        }
    }

    private static final Logger LOG = LogFactory.getLogger(com/nextedy/polarion/checklist/internal/hook/SaveHandler);
    private IDataService ds;
    private static IChecklistService checklistService = (IChecklistService)PlatformContext.getPlatform().lookupService(com/nextedy/polarion/checklist/IChecklistService);
    private boolean enabled;

}
