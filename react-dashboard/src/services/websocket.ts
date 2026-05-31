import { Client, IMessage } from '@stomp/stompjs';
import SockJS from 'sockjs-client';
import { LitterBoxEvent, HealthAlert, LoiteringEvent, LitterBoxOccupancy } from '../types';

type EventCallback = (event: LitterBoxEvent) => void;
type AlertCallback = (alert: HealthAlert) => void;
type LoiteringCallback = (event: LoiteringEvent) => void;
type OccupancyCallback = (occupancy: LitterBoxOccupancy) => void;

class WebSocketService {
  private client: Client | null = null;
  private eventCallbacks: EventCallback[] = [];
  private alertCallbacks: AlertCallback[] = [];
  private loiteringCallbacks: LoiteringCallback[] = [];
  private occupancyCallbacks: OccupancyCallback[] = [];

  connect() {
    const socket = new SockJS('http://localhost:8080/ws');

    this.client = new Client({
      webSocketFactory: () => socket,
      reconnectDelay: 5000,
      debug: (str) => {
        console.log(str);
      },
    });

    this.client.onConnect = () => {
      console.log('WebSocket connected');

      this.client?.subscribe('/topic/events', (message: IMessage) => {
        const event: LitterBoxEvent = JSON.parse(message.body);
        this.eventCallbacks.forEach(callback => callback(event));
      });

      this.client?.subscribe('/topic/alerts', (message: IMessage) => {
        const alert: HealthAlert = JSON.parse(message.body);
        this.alertCallbacks.forEach(callback => callback(alert));
      });

      this.client?.subscribe('/topic/loitering', (message: IMessage) => {
        const loiteringEvent: LoiteringEvent = JSON.parse(message.body);
        this.loiteringCallbacks.forEach(callback => callback(loiteringEvent));
      });

      this.client?.subscribe('/topic/occupancy', (message: IMessage) => {
        const occupancy: LitterBoxOccupancy = JSON.parse(message.body);
        this.occupancyCallbacks.forEach(callback => callback(occupancy));
      });
    };

    this.client.onDisconnect = () => {
      console.log('WebSocket disconnected');
    };

    this.client.activate();
  }

  disconnect() {
    if (this.client) {
      this.client.deactivate();
    }
  }

  onEvent(callback: EventCallback) {
    this.eventCallbacks.push(callback);
    return () => {
      this.eventCallbacks = this.eventCallbacks.filter(cb => cb !== callback);
    };
  }

  onAlert(callback: AlertCallback) {
    this.alertCallbacks.push(callback);
    return () => {
      this.alertCallbacks = this.alertCallbacks.filter(cb => cb !== callback);
    };
  }

  onLoitering(callback: LoiteringCallback) {
    this.loiteringCallbacks.push(callback);
    return () => {
      this.loiteringCallbacks = this.loiteringCallbacks.filter(cb => cb !== callback);
    };
  }

  onOccupancy(callback: OccupancyCallback) {
    this.occupancyCallbacks.push(callback);
    return () => {
      this.occupancyCallbacks = this.occupancyCallbacks.filter(cb => cb !== callback);
    };
  }
}

export const wsService = new WebSocketService();
