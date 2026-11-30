/* -*- Mode: java; tab-width: 8; indent-tabs-mode: nil; c-basic-offset: 4 -*-
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.monflabs.mozilla.javascript;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import org.monflabs.mozilla.javascript.Context.EvaluationMethod;
import org.monflabs.mozilla.javascript.ast.ErrorCollector;
import org.monflabs.mozilla.javascript.config.RhinoConfig;
import org.monflabs.mozilla.javascript.sourcemap.SourceMapper;

public class CompilerEnvirons {
    public CompilerEnvirons() {
        errorReporter = DefaultErrorReporter.instance;
        languageVersion = Context.VERSION_ECMASCRIPT;
        generateDebugInfo = true;
        reservedKeywordAsIdentifier = true;
        allowMemberExprAsFunctionName = false;
        xmlAvailable = true;
        evaluationMethod = EvaluationMethod.Compiler;
        generatingSource = true;
        strictMode = false;
        warningAsError = false;
        generateObserverCount = false;
        allowSharpComments = false;
    }

    public void initFromContext(Context cx) {
        setErrorReporter(cx.getErrorReporter());
        languageVersion = cx.getLanguageVersion();
        generateDebugInfo = (!cx.isGeneratingDebugChanged() || cx.isGeneratingDebug());
        debuggerAttached = cx.getDebugger() != null;
        reservedKeywordAsIdentifier = cx.hasFeature(Context.FEATURE_RESERVED_KEYWORD_AS_IDENTIFIER);
        allowMemberExprAsFunctionName = cx.hasFeature(Context.FEATURE_MEMBER_EXPR_AS_FUNCTION_NAME);
        strictMode = cx.hasFeature(Context.FEATURE_STRICT_MODE);
        warningAsError = cx.hasFeature(Context.FEATURE_WARNING_AS_ERROR);
        xmlAvailable = cx.hasFeature(Context.FEATURE_E4X);

        evaluationMethod = cx.getEvaluationMethod();

        generatingSource = cx.isGeneratingSource();
        activationNames = cx.activationNames;

        // Observer code generation in compiled code :
        generateObserverCount = cx.isGenerateObserverCount();
        securityController = cx.getSecurityController();
    }

    public final ErrorReporter getErrorReporter() {
        return errorReporter;
    }

    public void setErrorReporter(ErrorReporter errorReporter) {
        if (errorReporter == null) throw new IllegalArgumentException();
        this.errorReporter = errorReporter;
    }

    public void setSourceMapper(SourceMapper sourceMapper) {
        this.sourceMapper = sourceMapper;
    }

    public SourceMapper getSourceMapper() {
        return sourceMapper;
    }

    public SourceCodeProvider getSourceCodeProvider() {
        return sourceCodeProvider;
    }

    public void setSourceCodeProvider(SourceCodeProvider sourceCodeProvider) {
        this.sourceCodeProvider = sourceCodeProvider;
    }

    public final int getLanguageVersion() {
        return languageVersion;
    }

    /**
     * Whether the code is compiled for {@link Context#VERSION_ECMASCRIPT}: syntax and early errors
     * that may break existing code are only enabled then.
     *
     * @see Context#isLatestEcmaScript()
     */
    public final boolean isLatestEcmaScript() {
        return languageVersion >= Context.VERSION_ECMASCRIPT;
    }

    public void setLanguageVersion(int languageVersion) {
        Context.checkLanguageVersion(languageVersion);
        this.languageVersion = languageVersion;
    }

    /**
     * Whether the code is compiled for a debugger: its variables then stay in the activation, where
     * a debugger lists them, even those that no nested function refers to.
     *
     * @return true when the context had a debugger
     */
    public final boolean isDebuggerAttached() {
        return debuggerAttached;
    }

    /**
     * @param attached whether the code is compiled for a debugger
     */
    public void setDebuggerAttached(boolean attached) {
        debuggerAttached = attached;
    }

    public final boolean isGenerateDebugInfo() {
        return generateDebugInfo;
    }

    public void setGenerateDebugInfo(boolean flag) {
        this.generateDebugInfo = flag;
    }

    public final boolean isReservedKeywordAsIdentifier() {
        return reservedKeywordAsIdentifier;
    }

    public void setReservedKeywordAsIdentifier(boolean flag) {
        reservedKeywordAsIdentifier = flag;
    }

    /**
     * Extension to ECMA: if 'function &lt;name&gt;' is not followed by '(', assume &lt;name&gt;
     * starts a {@code memberExpr}
     */
    public final boolean isAllowMemberExprAsFunctionName() {
        return allowMemberExprAsFunctionName;
    }

    public void setAllowMemberExprAsFunctionName(boolean flag) {
        allowMemberExprAsFunctionName = flag;
    }

    public final boolean isXmlAvailable() {
        return xmlAvailable;
    }

    public void setXmlAvailable(boolean flag) {
        xmlAvailable = flag;
    }

    /**
     * @deprecated As of 1.8.0, use {@link #isInterpretedMode()} instead.
     */
    @Deprecated
    public final int getOptimizationLevel() {
        return evaluationMethod.level();
    }

    public final boolean isInterpretedMode() {
        return evaluationMethod.isInterpreted();
    }

    /**
     * @deprecated As of 1.8.0, use {@link #setInterpretedMode(boolean)} instead.
     */
    @Deprecated
    @SuppressWarnings("deprecation")
    public void setOptimizationLevel(int level) {
        this.evaluationMethod = EvaluationMethod.forLevel(level);
    }

    public void setEvaluationMethod(EvaluationMethod method) {
        this.evaluationMethod = method;
    }

    public void setInterpretedMode(boolean interpretedMode) {
        this.evaluationMethod =
                interpretedMode ? EvaluationMethod.Interpreter : EvaluationMethod.Compiler;
    }

    public final boolean isGeneratingSource() {
        return generatingSource;
    }

    public boolean getWarnTrailingComma() {
        return warnTrailingComma;
    }

    public void setWarnTrailingComma(boolean warn) {
        warnTrailingComma = warn;
    }

    public final boolean isStrictMode() {
        return strictMode;
    }

    public void setStrictMode(boolean strict) {
        strictMode = strict;
    }

    public final boolean reportWarningAsError() {
        return warningAsError;
    }

    /**
     * Specify whether or not source information should be generated.
     *
     * <p>Without source information, evaluating the "toString" method on JavaScript functions
     * produces only "[native code]" for the body of the function. Note that code generated without
     * source is not fully ECMA conformant.
     */
    public void setGeneratingSource(boolean generatingSource) {
        this.generatingSource = generatingSource;
    }

    /**
     * @return true iff code will be generated with callbacks to enable instruction thresholds
     */
    public boolean isGenerateObserverCount() {
        return generateObserverCount;
    }

    /**
     * Turn on or off generation of code with callbacks to track the count of executed instructions.
     * Currently only affects JVM byte code generation: this slows down the generated code, but code
     * generated without the callbacks will not be counted toward instruction thresholds. Rhino's
     * interpretive mode does instruction counting without inserting callbacks, so there is no
     * requirement to compile code differently.
     *
     * @param generateObserverCount if true, generated code will contain calls to accumulate an
     *     estimate of the instructions executed.
     */
    public void setGenerateObserverCount(boolean generateObserverCount) {
        this.generateObserverCount = generateObserverCount;
    }

    public boolean isRecordingComments() {
        return recordingComments;
    }

    public void setRecordingComments(boolean record) {
        recordingComments = record;
    }

    public boolean isRecordingLocalJsDocComments() {
        return recordingLocalJsDocComments;
    }

    public void setRecordingLocalJsDocComments(boolean record) {
        recordingLocalJsDocComments = record;
    }

    /**
     * Turn on or off full error recovery. In this mode, parse errors do not throw an exception, and
     * the parser attempts to build a full syntax tree from the input. Useful for IDEs and other
     * frontends.
     */
    public void setRecoverFromErrors(boolean recover) {
        recoverFromErrors = recover;
    }

    public boolean recoverFromErrors() {
        return recoverFromErrors;
    }

    /**
     * Puts the parser in "IDE" mode. This enables some slightly more expensive computations, such
     * as figuring out helpful error bounds.
     */
    public void setIdeMode(boolean ide) {
        ideMode = ide;
    }

    public boolean isIdeMode() {
        return ideMode;
    }

    public Set<String> getActivationNames() {
        return activationNames;
    }

    public void setActivationNames(Set<String> activationNames) {
        this.activationNames = activationNames;
    }

    /** Mozilla sources use the C preprocessor. */
    public void setAllowSharpComments(boolean allow) {
        allowSharpComments = allow;
    }

    public boolean getAllowSharpComments() {
        return allowSharpComments;
    }

    /** Allows usage of "super" everywhere, simulating that we are inside a method. */
    public void setAllowSuper(boolean allowSuper) {
        this.allowSuper = allowSuper;
    }

    public boolean isAllowSuper() {
        return allowSuper;
    }

    /** Whether the code is a direct eval in a derived class constructor (this bound by super()). */
    public void setInDerivedConstructor(boolean inDerivedConstructor) {
        this.inDerivedConstructor = inDerivedConstructor;
    }

    public boolean isInDerivedConstructor() {
        return inDerivedConstructor;
    }

    /** Whether the code is a direct eval in a function, where new.target is allowed. */
    public void setAllowNewTarget(boolean allowNewTarget) {
        this.allowNewTarget = allowNewTarget;
    }

    public boolean isAllowNewTarget() {
        return allowNewTarget;
    }

    public void setInEval(boolean inEval) {
        this.inEval = inEval;
    }

    /** Whether the source is a module (ECMA-262 16.2), compiled to the function of its body. */
    boolean isModule() {
        return module;
    }

    void setModule(boolean module) {
        this.module = module;
    }

    /** What the parse of a module recorded, once it is parsed. */
    ModuleInfo getModuleInfo() {
        return moduleInfo;
    }

    void setModuleInfo(ModuleInfo moduleInfo) {
        this.moduleInfo = moduleInfo;
    }

    public boolean isInEval() {
        return inEval;
    }

    /**
     * The names the vars and functions of the eval code being compiled may not declare (a
     * SyntaxError of EvalDeclarationInstantiation), or null.
     */
    public void setEvalForbiddenVarNames(Predicate<String> names) {
        this.evalForbiddenVarNames = names;
    }

    public Predicate<String> getEvalForbiddenVarNames() {
        return evalForbiddenVarNames;
    }

    /** The private names of the classes enclosing the eval code being compiled, or null. */
    public void setEvalPrivateNames(Predicate<String> names) {
        this.evalPrivateNames = names;
    }

    public Predicate<String> getEvalPrivateNames() {
        return evalPrivateNames;
    }

    /** Whether the eval code being compiled is in the initializer of a class field. */
    public void setEvalInFieldInitializer(boolean inFieldInitializer) {
        this.evalInFieldInitializer = inFieldInitializer;
    }

    public boolean isEvalInFieldInitializer() {
        return evalInFieldInitializer;
    }

    public void setHomeObject(Scriptable homeObject) {
        this.homeObjecgt = homeObject;
    }

    public Scriptable homeObject() {
        return homeObjecgt;
    }

    public void setSecurityDomain(Object domain) {
        this.securityDomain = domain;
    }

    public SecurityController securityController() {
        return securityController;
    }

    public Object securityDomain() {
        return securityDomain;
    }

    /**
     * Returns a {@code CompilerEnvirons} suitable for using Rhino in an IDE environment. Most
     * features are enabled by default. The {@link ErrorReporter} is set to an {@link
     * ErrorCollector}.
     */
    public static CompilerEnvirons ideEnvirons() {
        CompilerEnvirons env = new CompilerEnvirons();
        env.setRecoverFromErrors(true);
        env.setRecordingComments(true);
        env.setStrictMode(true);
        env.setWarnTrailingComma(true);
        env.setLanguageVersion(Context.VERSION_1_7);
        env.setReservedKeywordAsIdentifier(true);
        env.setIdeMode(true);
        env.setErrorReporter(new ErrorCollector());
        return env;
    }

    /**
     * The number of times the function at that source position has been split into smaller methods
     * (Splitter), after the class compiler found it too large: 0 if never.
     */
    public int getSplitLevel(int functionKey) {
        return splitLevels == null ? 0 : splitLevels.getOrDefault(functionKey, 0);
    }

    /**
     * Asks for the function at that source position to be split once more, after the class compiler
     * found it too large; false when it cannot be split further.
     */
    boolean splitFurther(int functionKey) {
        int level = getSplitLevel(functionKey);
        if (level >= Splitter.MAX_LEVEL
                || (unsplittable != null && unsplittable.contains(functionKey))) {
            return false;
        }
        if (splitLevels == null) {
            splitLevels = new HashMap<>();
        }
        splitLevels.put(functionKey, level + 1);
        return true;
    }

    /**
     * The number of classes the class compiler spreads the functions of a script over, after a
     * class exceeded a class file limit: 1 unless it did.
     */
    public int getClassUnits() {
        return classUnits;
    }

    /**
     * Asks for the functions of the script to be spread over more classes, after the class compiler
     * exceeded a class file limit having generated that many of them; false when it cannot help.
     */
    boolean spreadOverMoreClasses(ClassTooLargeException e) {
        int total = e.getTotal();
        int next =
                classUnits == 1
                        // twice the estimate from the share of the functions that fitted
                        ? (int) Math.ceil(2.0 * total / Math.max(e.getGenerated(), 1))
                        : classUnits * 2;
        next = Math.max(next, classUnits + 1);
        if (classUnits >= total || next > MAX_CLASS_UNITS) {
            return false;
        }
        classUnits = Math.min(next, total);
        return true;
    }

    private static final int MAX_CLASS_UNITS = 256;

    /** Forgets the functions to split: the script is interpreted. */
    void clearSplits() {
        splitLevels = null;
        wideJumps = null;
        noSplit = true;
    }

    /**
     * Whether the methods of the function at that source position branch with 32-bit offsets: its
     * jumps exceeded the 16-bit ones once it could not be split further.
     */
    public boolean hasWideJumps(int functionKey) {
        return FORCED_WIDE_JUMPS || (wideJumps != null && wideJumps.contains(functionKey));
    }

    /** For testing: every function branches with 32-bit offsets. */
    private static final boolean FORCED_WIDE_JUMPS = RhinoConfig.get("rhino.wideJumps", false);

    /** Asks for the function to branch with 32-bit offsets; false if it already does. */
    boolean useWideJumps(int functionKey) {
        if (wideJumps == null) {
            wideJumps = new HashSet<>();
        }
        return wideJumps.add(functionKey);
    }

    /**
     * Whether a function whose method is too large for the JIT is split once, as one too large for
     * a class file (Codegen#JIT_METHOD_LIMIT): under VERSION_ECMASCRIPT, and before it was split.
     */
    public boolean splitsForJit(int functionKey) {
        return jitSplits && canSplit() && isLatestEcmaScript() && getSplitLevel(functionKey) == 0;
    }

    /**
     * Lets the class compiler ask for functions too large for the JIT to be split: the compilation
     * is retried (Context#compileImpl), unlike that of ClassCompiler.
     */
    void enableJitSplits() {
        jitSplits = true;
    }

    /** Whether the functions of the script may be split (not when it is interpreted). */
    boolean canSplit() {
        return !noSplit && !isInterpretedMode();
    }

    void markUnsplittable(int functionKey) {
        if (unsplittable == null) {
            unsplittable = new HashSet<>();
        }
        unsplittable.add(functionKey);
    }

    private ErrorReporter errorReporter;
    private SourceMapper sourceMapper;
    private SourceCodeProvider sourceCodeProvider;

    private int languageVersion;
    private boolean generateDebugInfo;
    private boolean debuggerAttached;
    private boolean reservedKeywordAsIdentifier;
    private boolean allowMemberExprAsFunctionName;
    private boolean xmlAvailable;
    private EvaluationMethod evaluationMethod;
    private boolean generatingSource;
    private boolean strictMode;
    private boolean warningAsError;
    private boolean generateObserverCount;
    private boolean recordingComments;
    private boolean recordingLocalJsDocComments;
    private boolean recoverFromErrors;
    private boolean warnTrailingComma;
    private boolean ideMode;
    private boolean allowSharpComments;
    private boolean allowSuper;
    private boolean inDerivedConstructor;
    private boolean allowNewTarget;
    Set<String> activationNames;
    private boolean inEval;
    private boolean module;
    private ModuleInfo moduleInfo;
    private Predicate<String> evalForbiddenVarNames;
    private Predicate<String> evalPrivateNames;
    private boolean evalInFieldInitializer;
    private Scriptable homeObjecgt;
    private SecurityController securityController;
    private Object securityDomain;
    private Map<Integer, Integer> splitLevels;
    private Set<Integer> unsplittable;
    private Set<Integer> wideJumps;
    private boolean noSplit;

    private boolean jitSplits;

    private int classUnits = FORCED_CLASS_UNITS;

    /**
     * For testing: the number of classes compiled mode spreads every script over (1: only after a
     * class exceeded a class file limit).
     */
    private static final int FORCED_CLASS_UNITS =
            Math.max(1, RhinoConfig.get("rhino.classUnits", 1));
}
