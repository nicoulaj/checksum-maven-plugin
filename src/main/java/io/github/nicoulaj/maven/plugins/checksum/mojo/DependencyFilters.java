/*
 * checksum-maven-plugin - https://github.com/nicoulaj/checksum-maven-plugin
 * Copyright © 2010-2026 checksum-maven-plugin contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package io.github.nicoulaj.maven.plugins.checksum.mojo;

import org.apache.maven.artifact.Artifact;
import org.apache.maven.shared.artifact.filter.collection.ArtifactIdFilter;
import org.apache.maven.shared.artifact.filter.collection.GroupIdFilter;

import java.util.List;
import java.util.Set;

/**
 * Filters shared by the goals working on project dependencies.
 */
final class DependencyFilters
{
    private DependencyFilters()
    {
    }

    /**
     * Filter dependencies by groupId and artifactId, a null value disables a filter.
     */
    static Set<Artifact> filter( Set<Artifact> artifacts, String includeGroupIds, String excludeGroupIds,
                                 String includeArtifactIds, String excludeArtifactIds )
    {
        Set<Artifact> filtered = new GroupIdFilter( includeGroupIds, excludeGroupIds ).filter( artifacts );
        return new ArtifactIdFilter( includeArtifactIds, excludeArtifactIds ).filter( filtered );
    }

    /**
     * Filter by scope and type. Lists are empty rather than null when neither the parameter nor its user property is set,
     * and Maven does not trim values set with a user property.
     */
    static boolean isIncluded( Artifact artifact, List<String> scopes, List<String> types )
    {
        return isIncluded( artifact.getScope(), scopes ) && isIncluded( artifact.getType(), types );
    }

    private static boolean isIncluded( String value, List<String> included )
    {
        return included == null || included.isEmpty() || included.stream().anyMatch( i -> i.trim().equals( value ) );
    }
}
