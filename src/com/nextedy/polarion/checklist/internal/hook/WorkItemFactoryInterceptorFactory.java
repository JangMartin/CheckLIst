// Decompiled by Jad v1.5.8g. Copyright 2001 Pavel Kouznetsov.
// Jad home page: http://www.kpdus.com/jad.html
// Decompiler options: packimports(3) 
// Source File Name:   WorkItemFactoryInterceptorFactory.java

package com.nextedy.polarion.checklist.internal.hook;

import com.polarion.platform.persistence.IDataService;
import com.polarion.platform.persistence.model.*;
import com.polarion.subterra.base.SubterraURI;
import com.polarion.subterra.base.data.object.IDataObject;
import java.util.List;
import org.apache.hivemind.InterceptorStack;
import org.apache.hivemind.ServiceInterceptorFactory;
import org.apache.hivemind.internal.Module;

public class WorkItemFactoryInterceptorFactory
    implements ServiceInterceptorFactory
{

    public WorkItemFactoryInterceptorFactory(IDataService dataService)
    {
        this.dataService = dataService;
    }

    public void createInterceptor(InterceptorStack stack, Module arg1, List arg2)
    {
        final IPObjectFactory delegate = (IPObjectFactory)stack.peek();
        stack.push(new IPObjectFactory() {

            public Class getCommonSuperclass()
            {
                return delegate.getCommonSuperclass();
            }

            public IPObject createObjectForURI(SubterraURI uri, IDataService dataService)
            {
                return delegate.createObjectForURI(uri, WorkItemFactoryInterceptorFactory.this.dataService);
            }

            public IPObject createObjectForDAO(IDataObject dao, IDataService dataService)
            {
                return delegate.createObjectForDAO(dao, WorkItemFactoryInterceptorFactory.this.dataService);
            }

            public IPObject createNewObject(IPrototype prototype, IDataService dataService)
            {
                return delegate.createNewObject(prototype, WorkItemFactoryInterceptorFactory.this.dataService);
            }

            final WorkItemFactoryInterceptorFactory this$0;
            private final IPObjectFactory val$delegate;

            
            {
                this$0 = WorkItemFactoryInterceptorFactory.this;
                delegate = ipobjectfactory;
                super();
            }
        }
);
    }

    private IDataService dataService;

}
