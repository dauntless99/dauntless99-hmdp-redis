//package com.yang.lock.core;
//
//import org.aspectj.lang.JoinPoint;
//import org.aspectj.lang.reflect.MethodSignature;
//import com.yang.lock.annotation.YangLock;
//import com.yang.lock.annotation.YangLockKey;
//import org.springframework.context.expression.MethodBasedEvaluationContext;
//import org.springframework.core.DefaultParameterNameDiscoverer;
//import org.springframework.core.ParameterNameDiscoverer;
//import org.springframework.expression.EvaluationContext;
//import org.springframework.expression.ExpressionParser;
//import org.springframework.expression.spel.standard.SpelExpressionParser;
//import org.springframework.expression.spel.support.StandardEvaluationContext;
//import org.springframework.util.ObjectUtils;
//import org.springframework.util.StringUtils;
//
//import java.lang.reflect.Method;
//import java.lang.reflect.Parameter;
//import java.util.ArrayList;
//import java.util.List;
//
///**
// * <p>
// * 获取用户定义业务key
// * </p>
// * @author yang
// * @date 2023/7/13
// */
//public class BusinessKeyProvider {
//
//    private final ParameterNameDiscoverer nameDiscoverer = new DefaultParameterNameDiscoverer();
//
//    private final ExpressionParser parser = new SpelExpressionParser();
//
//    /**
//     * 如果用户自定义了业务名使用用户自定义的，没有使用全路径名和方法名
//     */
//    public String getKeyName(JoinPoint joinPoint, YangLock yangLock) {
//
//        Method method = getMethod(joinPoint);
//
//        List<String> definitionKeys = getSpelDefinitionKey(yangLock.keys(), method, joinPoint.getArgs());
//
//        List<String> keyList = new ArrayList<>(definitionKeys);
//
//        List<String> parameterKeys = getParameterKey(method.getParameters(), joinPoint.getArgs());
//
//        keyList.addAll(parameterKeys);
//
//        return StringUtils.collectionToDelimitedString(keyList,"","-","");
//    }
//
//    private Method getMethod(JoinPoint joinPoint) {
//
//        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
//
//        Method method = signature.getMethod();
//        // 如果是接口方法
//        if (method.getDeclaringClass().isInterface()) {
//            try {
//                //获取被代理的对象的类型，获取构造方法
//                method = joinPoint.getTarget().getClass().getDeclaredMethod(signature.getName(),method.getParameterTypes());
//
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//        }
//        return method;
//    }
//
//    private List<String> getSpelDefinitionKey(String[] definitionKeys, Method method, Object[] parameterValues) {
//
//        List<String> definitionKeyList = new ArrayList<>();
//
//        for (String definitionKey : definitionKeys) {
//
//            if (!ObjectUtils.isEmpty(definitionKey)) {
//
//                EvaluationContext context = new MethodBasedEvaluationContext(null, method, parameterValues, nameDiscoverer);
//
//                Object objKey = parser.parseExpression(definitionKey).getValue(context);
//
//                definitionKeyList.add(ObjectUtils.nullSafeToString(objKey));
//            }
//        }
//        return definitionKeyList;
//    }
//
//    private List<String> getParameterKey(Parameter[] parameters, Object[] parameterValues) {
//        List<String> parameterKey = new ArrayList<>();
//        for (int i = 0; i < parameters.length; i++) {
//            if (parameters[i].getAnnotation(YangLockKey.class) != null) {
//                YangLockKey keyAnnotation = parameters[i].getAnnotation(YangLockKey.class);
//                if (keyAnnotation.value().isEmpty()) {
//                    Object parameterValue = parameterValues[i];
//                    parameterKey.add(ObjectUtils.nullSafeToString(parameterValue));
//                } else {
//                    StandardEvaluationContext context = new StandardEvaluationContext(parameterValues[i]);
//                    Object key = parser.parseExpression(keyAnnotation.value()).getValue(context);
//                    parameterKey.add(ObjectUtils.nullSafeToString(key));
//                }
//            }
//        }
//        return parameterKey;
//    }
//}
