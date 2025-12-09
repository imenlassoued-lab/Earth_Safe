from pydantic import BaseModel, EmailStr
from typing import Optional
from datetime import datetime

class NotificationCreate(BaseModel):
    recipient: EmailStr
    subject: str
    message: str
    type: str = "email"

class NotificationResponse(BaseModel):
    id: int
    recipient: str
    subject: str
    message: str
    type: str
    status: str
    sent_at: Optional[datetime] = None
    created_at: datetime

    class Config:
        from_attributes = True

class TemplateNotificationRequest(BaseModel):
    recipient: EmailStr
    templateName: str
    variables: dict

class NotificationTemplateCreate(BaseModel):
    name: str
    subject: str
    template: str

class NotificationTemplateResponse(BaseModel):
    id: int
    name: str
    subject: str
    template: str
    created_at: datetime

    class Config:
        from_attributes = True
