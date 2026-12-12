package com.aquafarm.intel.config;
import com.aquafarm.intel.service.MqttIngestService;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.springframework.beans.factory.annotation.Value; import org.springframework.context.annotation.*; import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.integration.channel.DirectChannel; import org.springframework.integration.core.MessageProducer;
import org.springframework.integration.mqtt.core.*; import org.springframework.integration.mqtt.inbound.MqttPahoMessageDrivenChannelAdapter;
import org.springframework.integration.mqtt.support.DefaultPahoMessageConverter; import org.springframework.messaging.*;
@Configuration
public class MqttConfig {
  @Bean public MqttPahoClientFactory mqttClientFactory(@Value("${app.mqtt.broker}") String broker, @Value("${app.mqtt.username}") String user, @Value("${app.mqtt.password}") String pass){
    DefaultMqttPahoClientFactory f = new DefaultMqttPahoClientFactory(); MqttConnectOptions o = new MqttConnectOptions();
    o.setServerURIs(new String[]{broker}); o.setUserName(user); o.setPassword(pass.toCharArray()); o.setAutomaticReconnect(true); o.setCleanSession(true); o.setConnectionTimeout(10);
    f.setConnectionOptions(o); return f;
  }
  @Bean public MessageChannel mqttInputChannel(){ return new DirectChannel(); }
  @Bean public MessageProducer inbound(@Value("${app.mqtt.client-id}") String clientId, @Value("${app.mqtt.topic}") String topic, @Value("${app.mqtt.enabled:true}") boolean enabled, MqttPahoClientFactory f){
    MqttPahoMessageDrivenChannelAdapter a = new MqttPahoMessageDrivenChannelAdapter(clientId+"-in", f, topic);
    a.setCompletionTimeout(5000); a.setConverter(new DefaultPahoMessageConverter()); a.setQos(1); a.setOutputChannel(mqttInputChannel()); a.setAutoStartup(enabled); return a;
  }
  @Bean @ServiceActivator(inputChannel="mqttInputChannel")
  public MessageHandler handler(MqttIngestService ingest){ return msg -> ingest.handle((String) msg.getHeaders().get("mqtt_receivedTopic"), String.valueOf(msg.getPayload())); }
}
