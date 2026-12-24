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
package io.github.nicoulaj.maven.plugins.checksum.test.unit.execution;

import io.github.nicoulaj.maven.plugins.checksum.execution.target.ExecutionTarget;
import io.github.nicoulaj.maven.plugins.checksum.execution.target.ExecutionTargetCloseException;
import io.github.nicoulaj.maven.plugins.checksum.execution.target.ExecutionTargetWriteException;
import io.github.nicoulaj.maven.plugins.checksum.mojo.ChecksumFile;

/**
 * A target that can be initialized, but fails to write digests or to close.
 */
class FailingTarget
    implements ExecutionTarget
{
    private final boolean failOnWrite;

    FailingTarget( boolean failOnWrite )
    {
        this.failOnWrite = failOnWrite;
    }

    @Override
    public void init()
    {
    }

    @Override
    public void write( String digest, ChecksumFile file, String algorithm )
        throws ExecutionTargetWriteException
    {
        if ( failOnWrite )
        {
            throw new ExecutionTargetWriteException( "write failed" );
        }
    }

    @Override
    public void close( String subPath )
        throws ExecutionTargetCloseException
    {
        throw new ExecutionTargetCloseException( "close failed" );
    }
}
