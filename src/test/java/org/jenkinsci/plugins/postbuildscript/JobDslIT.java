package org.jenkinsci.plugins.postbuildscript;

import static org.junit.jupiter.api.Assertions.assertEquals;

import hudson.matrix.MatrixProject;
import hudson.model.FreeStyleProject;
import javaposse.jobdsl.plugin.ExecuteDslScripts;
import org.junit.jupiter.api.Test;
import org.jvnet.hudson.test.JenkinsRule;
import org.jvnet.hudson.test.junit.jupiter.WithJenkins;

@WithJenkins
class JobDslIT {

    /** The publisher has to be configured inside the publishers block of a matrix job (JENKINS-71923). */
    @Test
    void configuresMatrixJob(JenkinsRule jenkinsRule) throws Exception {
        FreeStyleProject seed = jenkinsRule.createFreeStyleProject("seed");
        ExecuteDslScripts dsl = new ExecuteDslScripts();
        dsl.setScriptText("""
                matrixJob('matrix') {
                    publishers {
                        matrixPostBuildScript {
                            genericScriptFiles {
                                scriptFile {
                                    results(['SUCCESS'])
                                    filePath('path/to/script')
                                    executeOn('MATRIX')
                                }
                            }
                            buildSteps {
                                postBuildStep {
                                    results(['SUCCESS'])
                                    buildSteps {
                                        shell {
                                            command('/path/to/script')
                                        }
                                    }
                                    stopOnFailure(false)
                                }
                            }
                            markBuildUnstable(false)
                        }
                    }
                }
                """);
        seed.getBuildersList().add(dsl);

        jenkinsRule.buildAndAssertSuccess(seed);

        MatrixProject project = jenkinsRule.jenkins.getItemByFullName("matrix", MatrixProject.class);
        MatrixPostBuildScript publisher = project.getPublishersList().get(MatrixPostBuildScript.class);
        assertEquals("path/to/script", publisher.getGenericScriptFiles().get(0).getFilePath());
        assertEquals(1, publisher.getBuildSteps().size());
    }
}
