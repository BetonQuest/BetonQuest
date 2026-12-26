package org.betonquest.betonquest.kernel.component;

import org.betonquest.betonquest.api.dependency.DependencyProvider;
import org.betonquest.betonquest.lib.dependency.component.AbstractCoreComponent;
import org.bukkit.plugin.Plugin;

import java.util.Set;

/**
 * The implementation of the {@link SchedulerComponent}
 */
public class SchedulerComponent extends AbstractCoreComponent {

    @Override
    public Set<Class<?>> requires() {
        return Set.of(Plugin.class);
    }

    @Override
    public Set<Class<?>> provides() {
        return super.provides();
    }

    @Override
    protected void load(final DependencyProvider dependencyProvider) {

    }
}
