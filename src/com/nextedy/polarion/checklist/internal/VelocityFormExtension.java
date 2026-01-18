// Decompiled by Jad v1.5.8g. Copyright 2001 Pavel Kouznetsov.
// Jad home page: http://www.kpdus.com/jad.html
// Decompiler options: packimports(3) 
// Source File Name:   VelocityFormExtension.java

package com.nextedy.polarion.checklist.internal;

import com.nextedy.polarion.commons.util.LogFactory;
import com.polarion.alm.tracker.model.IWorkItem;
import com.polarion.alm.ui.server.forms.extensions.IFormExtension;
import com.polarion.core.util.logging.Logger;
import com.polarion.platform.persistence.model.IPObject;
import java.io.*;
import java.util.Map;
import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.Velocity;
import org.apache.velocity.exception.*;

public abstract class VelocityFormExtension
    implements IFormExtension
{

    public VelocityFormExtension()
    {
    }

    public String render(IPObject object, Map attributes)
    {
        if(object != null && (object instanceof IWorkItem))
        {
            StringWriter writer = new StringWriter();
            try
            {
                VelocityContext vc = initContext((IWorkItem)object, attributes);
                runReport(vc, writer, getVelocityTemplate());
            }
            catch(Exception e)
            {
                log.error(e.getLocalizedMessage(), e);
                writer.append((new StringBuilder("<div style='border: 1px solid red;color: red;padding: 5px;'> ERROR:")).append(e.getLocalizedMessage()).append("</div>").toString());
            }
            return writer.toString();
        } else
        {
            return "";
        }
    }

    protected VelocityContext initContext(IWorkItem item, Map attributes)
    {
        VelocityContext velocityContext = new VelocityContext();
        velocityContext.put("workItem", item);
        velocityContext.put("formExtAttributes", attributes);
        return velocityContext;
    }

    private void runReport(VelocityContext velocityContext, Writer writer, String template)
        throws ParseErrorException, MethodInvocationException, ResourceNotFoundException, IOException
    {
        Velocity.evaluate(velocityContext, writer, "VFE", loadTemplate(template));
    }

    private String loadTemplate(String name)
        throws IOException
    {
        InputStream vm = null;
        String template;
        vm = getClass().getResourceAsStream(name);
        if(vm == null)
            throw new IOException((new StringBuilder("Template ")).append(name).append(" not found!").toString());
        StringBuffer vmTemplate = new StringBuffer();
        byte bytes[] = new byte[1024];
        int readBytes;
        while((readBytes = vm.read(bytes)) > 0) 
            vmTemplate.append(new String(bytes, 0, readBytes));
        template = vmTemplate.toString();
        break MISSING_BLOCK_LABEL_115;
        Exception exception;
        exception;
        if(vm != null)
            vm.close();
        throw exception;
        if(vm != null)
            vm.close();
        return template;
    }

    public abstract String getExtensionID();

    public abstract String getVelocityTemplate();

    private static Logger log = LogFactory.getLogger(com/nextedy/polarion/checklist/internal/VelocityFormExtension);

}
