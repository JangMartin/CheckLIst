// Decompiled by Jad v1.5.8g. Copyright 2001 Pavel Kouznetsov.
// Jad home page: http://www.kpdus.com/jad.html
// Decompiler options: packimports(3) 
// Source File Name:   DSInterceptorFactory.java

package com.nextedy.polarion.checklist.internal.hook;

import com.polarion.platform.persistence.IDataService;
import java.lang.reflect.Proxy;
import java.util.List;
import org.apache.hivemind.InterceptorStack;
import org.apache.hivemind.ServiceInterceptorFactory;
import org.apache.hivemind.internal.Module;

// Referenced classes of package com.nextedy.polarion.checklist.internal.hook:
//            SaveHandler

public class DSInterceptorFactory
    implements ServiceInterceptorFactory
{

    public DSInterceptorFactory()
    {
    }

    public void createInterceptor(InterceptorStack stack, Module module, List parameters)
    {
        IDataService ds = (IDataService)stack.peek();
        Object ssProxy = Proxy.newProxyInstance(getClass().getClassLoader(), new Class[] {
            com/polarion/platform/persistence/IDataService
        }, new SaveHandler(ds));
        stack.push(ssProxy);
    }
}
