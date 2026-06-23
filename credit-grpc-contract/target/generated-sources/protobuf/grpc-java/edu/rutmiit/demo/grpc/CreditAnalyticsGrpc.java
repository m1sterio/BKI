package edu.rutmiit.demo.grpc;

import static io.grpc.MethodDescriptor.generateFullMethodName;

/**
 */
@javax.annotation.Generated(
    value = "by gRPC proto compiler (version 1.66.0)",
    comments = "Source: credit_analytics.proto")
@io.grpc.stub.annotations.GrpcGenerated
public final class CreditAnalyticsGrpc {

  private CreditAnalyticsGrpc() {}

  public static final java.lang.String SERVICE_NAME = "creditanalytics.CreditAnalytics";

  // Static method descriptors that strictly reflect the proto.
  private static volatile io.grpc.MethodDescriptor<edu.rutmiit.demo.grpc.AnalyzeRecordRequest,
      edu.rutmiit.demo.grpc.CreditAnalysisResponse> getAnalyzeRecordMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "AnalyzeRecord",
      requestType = edu.rutmiit.demo.grpc.AnalyzeRecordRequest.class,
      responseType = edu.rutmiit.demo.grpc.CreditAnalysisResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<edu.rutmiit.demo.grpc.AnalyzeRecordRequest,
      edu.rutmiit.demo.grpc.CreditAnalysisResponse> getAnalyzeRecordMethod() {
    io.grpc.MethodDescriptor<edu.rutmiit.demo.grpc.AnalyzeRecordRequest, edu.rutmiit.demo.grpc.CreditAnalysisResponse> getAnalyzeRecordMethod;
    if ((getAnalyzeRecordMethod = CreditAnalyticsGrpc.getAnalyzeRecordMethod) == null) {
      synchronized (CreditAnalyticsGrpc.class) {
        if ((getAnalyzeRecordMethod = CreditAnalyticsGrpc.getAnalyzeRecordMethod) == null) {
          CreditAnalyticsGrpc.getAnalyzeRecordMethod = getAnalyzeRecordMethod =
              io.grpc.MethodDescriptor.<edu.rutmiit.demo.grpc.AnalyzeRecordRequest, edu.rutmiit.demo.grpc.CreditAnalysisResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "AnalyzeRecord"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  edu.rutmiit.demo.grpc.AnalyzeRecordRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  edu.rutmiit.demo.grpc.CreditAnalysisResponse.getDefaultInstance()))
              .setSchemaDescriptor(new CreditAnalyticsMethodDescriptorSupplier("AnalyzeRecord"))
              .build();
        }
      }
    }
    return getAnalyzeRecordMethod;
  }

  /**
   * Creates a new async stub that supports all call types for the service
   */
  public static CreditAnalyticsStub newStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<CreditAnalyticsStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<CreditAnalyticsStub>() {
        @java.lang.Override
        public CreditAnalyticsStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new CreditAnalyticsStub(channel, callOptions);
        }
      };
    return CreditAnalyticsStub.newStub(factory, channel);
  }

  /**
   * Creates a new blocking-style stub that supports unary and streaming output calls on the service
   */
  public static CreditAnalyticsBlockingStub newBlockingStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<CreditAnalyticsBlockingStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<CreditAnalyticsBlockingStub>() {
        @java.lang.Override
        public CreditAnalyticsBlockingStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new CreditAnalyticsBlockingStub(channel, callOptions);
        }
      };
    return CreditAnalyticsBlockingStub.newStub(factory, channel);
  }

  /**
   * Creates a new ListenableFuture-style stub that supports unary calls on the service
   */
  public static CreditAnalyticsFutureStub newFutureStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<CreditAnalyticsFutureStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<CreditAnalyticsFutureStub>() {
        @java.lang.Override
        public CreditAnalyticsFutureStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new CreditAnalyticsFutureStub(channel, callOptions);
        }
      };
    return CreditAnalyticsFutureStub.newStub(factory, channel);
  }

  /**
   */
  public interface AsyncService {

    /**
     */
    default void analyzeRecord(edu.rutmiit.demo.grpc.AnalyzeRecordRequest request,
        io.grpc.stub.StreamObserver<edu.rutmiit.demo.grpc.CreditAnalysisResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getAnalyzeRecordMethod(), responseObserver);
    }
  }

  /**
   * Base class for the server implementation of the service CreditAnalytics.
   */
  public static abstract class CreditAnalyticsImplBase
      implements io.grpc.BindableService, AsyncService {

    @java.lang.Override public final io.grpc.ServerServiceDefinition bindService() {
      return CreditAnalyticsGrpc.bindService(this);
    }
  }

  /**
   * A stub to allow clients to do asynchronous rpc calls to service CreditAnalytics.
   */
  public static final class CreditAnalyticsStub
      extends io.grpc.stub.AbstractAsyncStub<CreditAnalyticsStub> {
    private CreditAnalyticsStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected CreditAnalyticsStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new CreditAnalyticsStub(channel, callOptions);
    }

    /**
     */
    public void analyzeRecord(edu.rutmiit.demo.grpc.AnalyzeRecordRequest request,
        io.grpc.stub.StreamObserver<edu.rutmiit.demo.grpc.CreditAnalysisResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getAnalyzeRecordMethod(), getCallOptions()), request, responseObserver);
    }
  }

  /**
   * A stub to allow clients to do synchronous rpc calls to service CreditAnalytics.
   */
  public static final class CreditAnalyticsBlockingStub
      extends io.grpc.stub.AbstractBlockingStub<CreditAnalyticsBlockingStub> {
    private CreditAnalyticsBlockingStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected CreditAnalyticsBlockingStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new CreditAnalyticsBlockingStub(channel, callOptions);
    }

    /**
     */
    public edu.rutmiit.demo.grpc.CreditAnalysisResponse analyzeRecord(edu.rutmiit.demo.grpc.AnalyzeRecordRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getAnalyzeRecordMethod(), getCallOptions(), request);
    }
  }

  /**
   * A stub to allow clients to do ListenableFuture-style rpc calls to service CreditAnalytics.
   */
  public static final class CreditAnalyticsFutureStub
      extends io.grpc.stub.AbstractFutureStub<CreditAnalyticsFutureStub> {
    private CreditAnalyticsFutureStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected CreditAnalyticsFutureStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new CreditAnalyticsFutureStub(channel, callOptions);
    }

    /**
     */
    public com.google.common.util.concurrent.ListenableFuture<edu.rutmiit.demo.grpc.CreditAnalysisResponse> analyzeRecord(
        edu.rutmiit.demo.grpc.AnalyzeRecordRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getAnalyzeRecordMethod(), getCallOptions()), request);
    }
  }

  private static final int METHODID_ANALYZE_RECORD = 0;

  private static final class MethodHandlers<Req, Resp> implements
      io.grpc.stub.ServerCalls.UnaryMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.ServerStreamingMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.ClientStreamingMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.BidiStreamingMethod<Req, Resp> {
    private final AsyncService serviceImpl;
    private final int methodId;

    MethodHandlers(AsyncService serviceImpl, int methodId) {
      this.serviceImpl = serviceImpl;
      this.methodId = methodId;
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("unchecked")
    public void invoke(Req request, io.grpc.stub.StreamObserver<Resp> responseObserver) {
      switch (methodId) {
        case METHODID_ANALYZE_RECORD:
          serviceImpl.analyzeRecord((edu.rutmiit.demo.grpc.AnalyzeRecordRequest) request,
              (io.grpc.stub.StreamObserver<edu.rutmiit.demo.grpc.CreditAnalysisResponse>) responseObserver);
          break;
        default:
          throw new AssertionError();
      }
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("unchecked")
    public io.grpc.stub.StreamObserver<Req> invoke(
        io.grpc.stub.StreamObserver<Resp> responseObserver) {
      switch (methodId) {
        default:
          throw new AssertionError();
      }
    }
  }

  public static final io.grpc.ServerServiceDefinition bindService(AsyncService service) {
    return io.grpc.ServerServiceDefinition.builder(getServiceDescriptor())
        .addMethod(
          getAnalyzeRecordMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              edu.rutmiit.demo.grpc.AnalyzeRecordRequest,
              edu.rutmiit.demo.grpc.CreditAnalysisResponse>(
                service, METHODID_ANALYZE_RECORD)))
        .build();
  }

  private static abstract class CreditAnalyticsBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoFileDescriptorSupplier, io.grpc.protobuf.ProtoServiceDescriptorSupplier {
    CreditAnalyticsBaseDescriptorSupplier() {}

    @java.lang.Override
    public com.google.protobuf.Descriptors.FileDescriptor getFileDescriptor() {
      return edu.rutmiit.demo.grpc.CreditAnalyticsOuterClass.getDescriptor();
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.ServiceDescriptor getServiceDescriptor() {
      return getFileDescriptor().findServiceByName("CreditAnalytics");
    }
  }

  private static final class CreditAnalyticsFileDescriptorSupplier
      extends CreditAnalyticsBaseDescriptorSupplier {
    CreditAnalyticsFileDescriptorSupplier() {}
  }

  private static final class CreditAnalyticsMethodDescriptorSupplier
      extends CreditAnalyticsBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoMethodDescriptorSupplier {
    private final java.lang.String methodName;

    CreditAnalyticsMethodDescriptorSupplier(java.lang.String methodName) {
      this.methodName = methodName;
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.MethodDescriptor getMethodDescriptor() {
      return getServiceDescriptor().findMethodByName(methodName);
    }
  }

  private static volatile io.grpc.ServiceDescriptor serviceDescriptor;

  public static io.grpc.ServiceDescriptor getServiceDescriptor() {
    io.grpc.ServiceDescriptor result = serviceDescriptor;
    if (result == null) {
      synchronized (CreditAnalyticsGrpc.class) {
        result = serviceDescriptor;
        if (result == null) {
          serviceDescriptor = result = io.grpc.ServiceDescriptor.newBuilder(SERVICE_NAME)
              .setSchemaDescriptor(new CreditAnalyticsFileDescriptorSupplier())
              .addMethod(getAnalyzeRecordMethod())
              .build();
        }
      }
    }
    return result;
  }
}
