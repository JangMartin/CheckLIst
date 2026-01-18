// Decompiled by Jad v1.5.8g. Copyright 2001 Pavel Kouznetsov.
// Jad home page: http://www.kpdus.com/jad.html
// Decompiler options: packimports(3) 
// Source File Name:   ChecklistFormExtensionsModule.java

package com.nextedy.polarion.checklist.internal;

import com.google.inject.AbstractModule;
import com.google.inject.binder.LinkedBindingBuilder;
import com.polarion.alm.ui.server.forms.extensions.FormExtensionContribution;
import com.polarion.platform.guice.internal.Contributions;

// Referenced classes of package com.nextedy.polarion.checklist.internal:
//            ChecklistFormExtension

public class ChecklistFormExtensionsModule extends AbstractModule
{

    public ChecklistFormExtensionsModule()
    {
    }

    protected void configure()
    {
        Contributions contributions = new Contributions(binder(), com/polarion/alm/ui/server/forms/extensions/FormExtensionContribution);
        contributions.addBinding().toInstance(new FormExtensionContribution(com/nextedy/polarion/checklist/internal/ChecklistFormExtension, "ChecklistFormExtension"));
    }
}
