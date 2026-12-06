package com.myorg;

import software.amazon.awscdk.Duration;
import software.amazon.awscdk.services.cloudwatch.Alarm;
import software.amazon.awscdk.services.cloudwatch.ComparisonOperator;
import software.amazon.awscdk.services.cloudwatch.MetricOptions;
import software.amazon.awscdk.services.lambda.Code;
import software.amazon.awscdk.services.lambda.Function;
import software.amazon.awscdk.services.lambda.Runtime;
import software.constructs.Construct;
import software.amazon.awscdk.Stack;
import software.amazon.awscdk.StackProps;

public class InfraStack extends Stack {
    public InfraStack(final Construct scope, final String id) {
        this(scope, id, null);
    }

    public InfraStack(final Construct scope, final String id, final StackProps props) {
        super(scope, id, props);

        Function lambdaFunction = Function.Builder.create(this, "MyFunction")
                .runtime(Runtime.JAVA_25)
                .handler("com.emard.MyHandler::handleRequest")
                .code(Code.fromAsset("../services/target/services-1.0-SNAPSHOT.jar"))
                .memorySize(512)
                .build();

        Alarm errorAlarm = Alarm.Builder.create(this, "LambdaErrorAlarmId")
                .metric(lambdaFunction.metricErrors(MetricOptions.builder()
                        .period(Duration.minutes(5))
                        .build()))
                .threshold(1)
                .evaluationPeriods(1)
                .alarmDescription("Alerte en cas d'erreur sur la fonction Lambda")
                .comparisonOperator(ComparisonOperator.GREATER_THAN_OR_EQUAL_TO_THRESHOLD)
                .build();

        // 1. Référencer le profil d'inférence système existant (aucune ressource CloudFormation créée)
        /*String inferenceProfileId = "us.anthropic.claude-3-sonnet-20240229-v1:0";
        String inferenceProfileArn = "arn:aws:bedrock:us-east-1:508266022496:inference-profile/" + inferenceProfileId;

        // Create or reference an existing L1 CfnApplicationInferenceProfile
        CfnApplicationInferenceProfile cfnProfile = CfnApplicationInferenceProfile.Builder.create(this, "CfnProfile")
                .inferenceProfileName("my-cfn-profile")
                .modelSource(CfnApplicationInferenceProfile.InferenceProfileModelSourceProperty.builder()
                        .copyFrom(BedrockFoundationModel.ANTHROPIC_CLAUDE_3_5_SONNET_V1_0.getInvokableArn())
                        .build())
                .description("Profile created via L1 construct")
                .build();

        // Import the L1 construct as an L2 ApplicationInferenceProfile
        //IInferenceProfile importedFromCfn = ApplicationInferenceProfile.fromCfnApplicationInferenceProfile(cfnProfile);

        Function lambdaFunction = Function.Builder.create(this, "MyFunction")
                .runtime(Runtime.JAVA_25)
                .handler("com.emard.MyHandler::handleRequest")
                .code(Code.fromAsset("../services/target/services-1.0-SNAPSHOT.jar"))
                .memorySize(512)
                .environment(Map.of(
                        "INFERENCE_PROFILE_ID", inferenceProfileId
                ))
                .build();

        // 3. Donner à la Lambda le droit d'invoquer le profil ET les modèles sous-jacents
        lambdaFunction.addToRolePolicy(PolicyStatement.Builder.create()
                .actions(List.of("bedrock:InvokeModel", "bedrock:InvokeModelWithResponseStream"))
                .resources(List.of(
                        inferenceProfileArn,
                        "arn:aws:bedrock:us-east-1::foundation-model/anthropic.claude-3-sonnet-20240229-v1:0",
                        "arn:aws:bedrock:us-west-2::foundation-model/anthropic.claude-3-sonnet-20240229-v1:0"
                ))
                .build());*/

        //importedFromCfn.grantProfileUsage(lambdaFunction);
    }
}
