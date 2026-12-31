"""Asynchronous RabbitMQ publisher for speech analysis completion events."""

import logging
import os
from typing import Optional

import aio_pika

from app.schemas.speech_schema import SpeechAnalysisCompletedEvent

logger = logging.getLogger("ai_speech_analysis.rabbitmq")


class RabbitMQPublisher:
    """Manages RabbitMQ connection and publishes domain events."""

    def __init__(self) -> None:
        self.rabbitmq_url: str = os.getenv(
            "RABBITMQ_URL", "amqp://guest:guest@localhost:5672/"
        )
        self.exchange_name: str = os.getenv("RABBITMQ_EXCHANGE", "speakup.events")
        self.queue_name: str = os.getenv("RABBITMQ_QUEUE", "speech-analysis-queue")
        self.routing_key: str = os.getenv(
            "RABBITMQ_ROUTING_KEY", "speech.analysis.completed"
        )
        self._connection: Optional[aio_pika.abc.AbstractRobustConnection] = None
        self._channel: Optional[aio_pika.abc.AbstractChannel] = None
        self._exchange: Optional[aio_pika.abc.AbstractExchange] = None

    async def connect(self) -> None:
        """Connect to RabbitMQ and declare exchange, queue, and binding."""
        try:
            self._connection = await aio_pika.connect_robust(self.rabbitmq_url)
            self._channel = await self._connection.channel()
            self._exchange = await self._channel.declare_exchange(
                self.exchange_name,
                aio_pika.ExchangeType.TOPIC,
                durable=True,
            )
            queue = await self._channel.declare_queue(
                self.queue_name,
                durable=True,
            )
            await queue.bind(self._exchange, routing_key=self.routing_key)
            logger.info(
                f"[RabbitMQ] Connected: exchange='{self.exchange_name}', "
                f"queue='{self.queue_name}', routing_key='{self.routing_key}'."
            )
        except Exception as exc:
            logger.warning(
                f"[RabbitMQ] Could not connect to {self.rabbitmq_url}: {exc}. "
                "Events will be skipped until RabbitMQ is available."
            )
            self._connection = None
            self._channel = None
            self._exchange = None

    async def close(self) -> None:
        """Close the RabbitMQ connection cleanly."""
        if self._connection and not self._connection.is_closed:
            try:
                await self._connection.close()
                logger.info("[RabbitMQ] Connection closed.")
            except Exception as exc:
                logger.warning(f"[RabbitMQ] Error closing connection: {exc}")

    async def publish_analysis_completed(
        self, event: SpeechAnalysisCompletedEvent
    ) -> None:
        """Publish a speech analysis completed event to RabbitMQ."""
        if self._exchange is None:
            await self.connect()
        if self._exchange is None:
            logger.warning(
                "[RabbitMQ] Skipping event publication (broker unavailable)."
            )
            return

        try:
            message = aio_pika.Message(
                body=event.model_dump_json().encode("utf-8"),
                content_type="application/json",
                delivery_mode=aio_pika.DeliveryMode.PERSISTENT,
            )
            await self._exchange.publish(message, routing_key=self.routing_key)
            logger.info(
                f"[RabbitMQ] Published '{event.eventType}' to '{self.exchange_name}' "
                f"with routing key '{self.routing_key}' (recordingId={event.recordingId})."
            )
        except Exception as exc:
            logger.warning(f"[RabbitMQ] Failed to publish event: {exc}")


rabbitmq_publisher = RabbitMQPublisher()
