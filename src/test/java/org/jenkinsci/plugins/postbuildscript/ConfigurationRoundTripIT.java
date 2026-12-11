package org.jenkinsci.plugins.postbuildscript;

import static org.junit.jupiter.api.Assertions.assertEquals;

import hudson.model.FreeStyleProject;
import hudson.plugins.parameterizedtrigger.BlockableBuildTriggerConfig;
import hudson.plugins.parameterizedtrigger.TriggerBuilder;
import java.util.Collections;
import org.jenkinsci.plugins.postbuildscript.model.PostBuildStep;
import org.junit.jupiter.api.Test;
import org.jvnet.hudson.test.JenkinsRule;
import org.jvnet.hudson.test.junit.jupiter.WithJenkins;

@WithJenkins
class ConfigurationRoundTripIT {

    /** Saving a job must keep build steps that bring their own nested form, here a trigger (JENKINS-68548). */
    @Test
    void savingJobKeepsTriggerBuildStep(JenkinsRule jenkinsRule) throws Exception {
        TriggerBuilder trigger = new TriggerBuilder(new BlockableBuildTriggerConfig("downstream", null, null));
        PostBuildStep step = new PostBuildStep(Collections.singleton("SUCCESS"), Collections.singleton(trigger), false);
        FreeStyleProject project = jenkinsRule.createFreeStyleProject();
        project.getPublishersList()
                .add(new PostBuildScript(
                        Collections.emptyList(),
                        Collections.emptyList(),
                        Collections.emptyList(),
                        Collections.singleton(step),
                        false));

        jenkinsRule.configRoundtrip(project);

        PostBuildStep saved = project.getPublishersList()
                .get(PostBuildScript.class)
                .getBuildSteps()
                .iterator()
                .next();
        TriggerBuilder savedTrigger =
                (TriggerBuilder) saved.getBuildSteps().iterator().next();
        assertEquals("downstream", savedTrigger.getConfigs().get(0).getProjects());
    }
}
