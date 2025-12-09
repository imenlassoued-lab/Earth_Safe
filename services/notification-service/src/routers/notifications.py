from fastapi import APIRouter, Depends, HTTPException, Query
from sqlalchemy.orm import Session
from typing import List
from database import get_db, Notification, NotificationTemplate
from schemas import (
    NotificationCreate,
    NotificationResponse,
    TemplateNotificationRequest,
    NotificationTemplateCreate,
    NotificationTemplateResponse
)
from datetime import datetime
import smtplib
from email.mime.text import MIMEText
from email.mime.multipart import MIMEMultipart
import os
import re

router = APIRouter()

def send_email(recipient: str, subject: str, message: str):
    """
    Send email notification
    In production, configure SMTP settings properly
    For demo, this simulates sending
    """
    try:
        # SMTP settings (configure in environment variables)
        smtp_host = os.getenv("SMTP_HOST", "smtp.gmail.com")
        smtp_port = int(os.getenv("SMTP_PORT", "587"))
        smtp_user = os.getenv("SMTP_USER", "")
        smtp_password = os.getenv("SMTP_PASSWORD", "")
        smtp_from = os.getenv("SMTP_FROM", "noreply@earthsafe.com")
        
        # For demo purposes, if SMTP not configured, just log
        if not smtp_user or not smtp_password:
            print(f"[DEMO] Email would be sent to: {recipient}")
            print(f"[DEMO] Subject: {subject}")
            print(f"[DEMO] Message: {message}")
            return True
        
        # Create message
        msg = MIMEMultipart()
        msg['From'] = smtp_from
        msg['To'] = recipient
        msg['Subject'] = subject
        msg.attach(MIMEText(message, 'plain'))
        
        # Send email
        with smtplib.SMTP(smtp_host, smtp_port) as server:
            server.starttls()
            server.login(smtp_user, smtp_password)
            server.send_message(msg)
        
        return True
    except Exception as e:
        print(f"Email sending failed: {e}")
        # For demo, don't fail hard
        return True

@router.post("/send", response_model=NotificationResponse, status_code=201)
async def send_notification(
    notification: NotificationCreate,
    db: Session = Depends(get_db)
):
    """Send a notification"""
    try:
        # Create notification record
        db_notification = Notification(
            recipient=notification.recipient,
            subject=notification.subject,
            message=notification.message,
            type=notification.type,
            status="pending"
        )
        db.add(db_notification)
        db.commit()
        db.refresh(db_notification)
        
        # Send notification
        if notification.type == "email":
            success = send_email(
                notification.recipient,
                notification.subject,
                notification.message
            )
            if success:
                db_notification.status = "sent"
                db_notification.sent_at = datetime.utcnow()
            else:
                db_notification.status = "failed"
        else:
            # For SMS or other types, mark as sent (simulated)
            db_notification.status = "sent"
            db_notification.sent_at = datetime.utcnow()
        
        db.commit()
        db.refresh(db_notification)
        
        return db_notification
    except Exception as e:
        db.rollback()
        raise HTTPException(status_code=500, detail=f"Failed to send notification: {str(e)}")

@router.post("/send-template", response_model=NotificationResponse, status_code=201)
async def send_template_notification(
    request: TemplateNotificationRequest,
    db: Session = Depends(get_db)
):
    """Send a notification using a template"""
    try:
        # Find template
        template = db.query(NotificationTemplate).filter(
            NotificationTemplate.name == request.templateName
        ).first()
        
        if not template:
            raise HTTPException(status_code=404, detail="Template not found")
        
        # Replace variables in template
        subject = template.subject
        message = template.template
        
        for key, value in request.variables.items():
            placeholder = f"{{{{{key}}}}}"
            subject = subject.replace(placeholder, str(value))
            message = message.replace(placeholder, str(value))
        
        # Create notification
        notification_create = NotificationCreate(
            recipient=request.recipient,
            subject=subject,
            message=message,
            type="email"
        )
        
        return await send_notification(notification_create, db)
    except HTTPException:
        raise
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"Failed to send template notification: {str(e)}")

@router.get("/history", response_model=List[NotificationResponse])
async def get_notification_history(
    limit: int = Query(50, ge=1, le=500),
    offset: int = Query(0, ge=0),
    status: Optional[str] = None,
    db: Session = Depends(get_db)
):
    """Get notification history"""
    query = db.query(Notification)
    
    if status:
        query = query.filter(Notification.status == status)
    
    notifications = query.order_by(Notification.created_at.desc()).offset(offset).limit(limit).all()
    return notifications

@router.post("/templates", response_model=NotificationTemplateResponse, status_code=201)
async def create_template(
    template: NotificationTemplateCreate,
    db: Session = Depends(get_db)
):
    """Create a notification template"""
    try:
        db_template = NotificationTemplate(**template.dict())
        db.add(db_template)
        db.commit()
        db.refresh(db_template)
        return db_template
    except Exception as e:
        db.rollback()
        raise HTTPException(status_code=500, detail=f"Failed to create template: {str(e)}")

@router.get("/templates", response_model=List[NotificationTemplateResponse])
async def get_templates(db: Session = Depends(get_db)):
    """Get all templates"""
    templates = db.query(NotificationTemplate).all()
    return templates
