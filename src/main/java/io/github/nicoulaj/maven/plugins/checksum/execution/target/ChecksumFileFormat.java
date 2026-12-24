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
package io.github.nicoulaj.maven.plugins.checksum.execution.target;

import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * The formats available for individual checksum files.
 *
 * @since 2.0.0
 */
public enum ChecksumFileFormat
{
    /**
     * Only the digest.
     */
    PLAIN
        {
            @Override
            public String format( String digest, String algorithm, String fileName )
            {
                return digest;
            }
        },

    /**
     * The GNU coreutils format, as written by {@code sha256sum}.
     */
    GNU
        {
            @Override
            public String format( String digest, String algorithm, String fileName )
            {
                return digest + "  " + fileName + "\n";
            }
        },

    /**
     * The BSD format, as written by {@code sha256sum --tag}.
     */
    BSD
        {
            @Override
            public String format( String digest, String algorithm, String fileName )
            {
                return BSD_NAMES.getOrDefault( algorithm, algorithm ) + " (" + fileName + ") = " + digest + "\n";
            }
        };

    /**
     * Algorithm names that differ from the ones used by checksum-maven-plugin in the BSD format.
     */
    private static final Map<String, String> BSD_NAMES =
        Map.ofEntries( Map.entry( "SHA", "SHA1" ), Map.entry( "SHA-1", "SHA1" ), Map.entry( "SHA-224", "SHA224" ),
                       Map.entry( "SHA-256", "SHA256" ), Map.entry( "SHA-384", "SHA384" ),
                       Map.entry( "SHA-512", "SHA512" ), Map.entry( "SHA-512/224", "SHA512t224" ),
                       Map.entry( "SHA-512/256", "SHA512t256" ), Map.entry( "RIPEMD160", "RMD160" ),
                       Map.entry( "BLAKE2B-160", "BLAKE2b-160" ), Map.entry( "BLAKE2B-256", "BLAKE2b-256" ),
                       Map.entry( "BLAKE2B-384", "BLAKE2b-384" ), Map.entry( "BLAKE2B-512", "BLAKE2b" ),
                       Map.entry( "BLAKE3-256", "BLAKE3" ) );

    /**
     * Format the content of a checksum file.
     *
     * @param digest    the digest.
     * @param algorithm the algorithm used to compute the digest.
     * @param fileName  the name of the file from which the digest was computed.
     * @return the content of the checksum file.
     */
    public abstract String format( String digest, String algorithm, String fileName );

    /**
     * Get the format with the given name, ignoring case.
     *
     * @param name the format name.
     * @return the format.
     * @throws IllegalArgumentException if there is no such format.
     */
    public static ChecksumFileFormat of( String name )
    {
        return Arrays.stream( values() )
            .filter( format -> format.name().equalsIgnoreCase( name ) )
            .findFirst()
            .orElseThrow( () -> new IllegalArgumentException(
                "Unsupported output format '" + name + "', supported formats are " + Arrays.stream( values() )
                    .map( format -> format.name().toLowerCase( Locale.ROOT ) )
                    .collect( Collectors.joining( ", " ) ) + "." ) );
    }
}
