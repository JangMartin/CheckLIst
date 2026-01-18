// Decompiled by Jad v1.5.8g. Copyright 2001 Pavel Kouznetsov.
// Jad home page: http://www.kpdus.com/jad.html
// Decompiler options: packimports(3) 
// Source File Name:   ChecklistFormExtension.java

package com.nextedy.polarion.checklist.internal;

import com.nextedy.polarion.checklist.ChecklistProduct;
import com.nextedy.polarion.checklist.IChecklistService;
import com.nextedy.polarion.commons.util.LogFactory;
import com.polarion.alm.tracker.model.ITypeOpt;
import com.polarion.alm.tracker.model.IWorkItem;
import com.polarion.core.util.logging.Logger;
import com.polarion.platform.core.IPlatform;
import com.polarion.platform.core.PlatformContext;
import java.util.Map;
import org.apache.velocity.VelocityContext;

// Referenced classes of package com.nextedy.polarion.checklist.internal:
//            VelocityFormExtension

public class ChecklistFormExtension extends VelocityFormExtension
{

    public ChecklistFormExtension()
    {
    }

    public String getExtensionID()
    {
        return "ChecklistFormExtension";
    }

    public String getVelocityTemplate()
    {
        return "checklist-form.vm";
    }

    protected VelocityContext initContext(IWorkItem item, Map attributes)
    {
        String chlid = (String)attributes.get("checklistId");
        if(chlid == null)
        {
            throw new RuntimeException("Checklist ID not set for extension.");
        } else
        {
            VelocityContext velocityContext = super.initContext(item, attributes);
            velocityContext.put("checklistId", chlid);
            velocityContext.put("typeId", item.getType().getId());
            velocityContext.put("projectId", item.getProjectId());
            velocityContext.put("checklistVersion", ChecklistProduct.getInstance().getLicense());
            velocityContext.put("checklistService", checklistService);
            velocityContext.put("license", ChecklistProduct.getInstance().getLicense());
            velocityContext.put("checklist", checklistService.parse(item, chlid));
            velocityContext.put("checklistConf", checklistService.getChecklistConf(item, chlid));
            return velocityContext;
        }
    }

    public static final String ID = "ChecklistFormExtension";
    private static IChecklistService checklistService = (IChecklistService)PlatformContext.getPlatform().lookupService(com/nextedy/polarion/checklist/IChecklistService);
    private static Logger log = LogFactory.getLogger(com/nextedy/polarion/checklist/internal/ChecklistFormExtension);

}
