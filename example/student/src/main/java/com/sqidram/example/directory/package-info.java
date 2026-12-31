// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
/**
 * Directory: a search engine copy of the students, kept in Elasticsearch.
 *
 * <p>It shows a read model that lives in another storage than the data it copies. It listens to the
 * events of the student module, writes its own documents, and answers searches with its own search
 * contract ({@code StudentCardView}). The student module does not know it exists.
 */
@BoundedContext(name = "Directory")
@NullMarked
package com.sqidram.example.directory;

import org.jmolecules.ddd.annotation.BoundedContext;
import org.jspecify.annotations.NullMarked;
