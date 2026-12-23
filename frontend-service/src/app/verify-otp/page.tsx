"use client";

import Link from "next/link";
import { Suspense, useState } from "react";
import { useRouter, useSearchParams } from "next/navigation";
import { CheckCircle2, Loader2, MailCheck, Send } from "lucide-react";
import { toast } from "sonner";
import { otpApi } from "@/lib/api";
import { useAuth } from "@/context/AuthContext";
import { Button } from "@/components/ui/button";
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from "@/components/ui/card";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { extractErrorMessage } from "@/lib/utils";

function VerifyOtpContent() {
  const router = useRouter();
  const searchParams = useSearchParams();
  const { user, refreshUser } = useAuth();

  const [userIdInput, setUserIdInput] = useState(
    searchParams.get("userId") || (user ? String(user.userId) : "")
  );
  const emailHint = searchParams.get("email") || user?.email || "";
  const [otp, setOtp] = useState("");
  const [sending, setSending] = useState(false);
  const [verifying, setVerifying] = useState(false);
  const [verified, setVerified] = useState(false);

  const handleSendOtp = async () => {
    const id = Number(userIdInput);
    if (!Number.isFinite(id) || id <= 0) {
      toast.error("Enter a valid User ID first");
      return;
    }
    setSending(true);
    try {
      const { data } = await otpApi.send(id);
      toast.success(`OTP dispatched to ${data.object}`);
    } catch (err) {
      toast.error(extractErrorMessage(err, "Failed to send OTP"));
    } finally {
      setSending(false);
    }
  };

  const handleVerify = async (e: React.FormEvent) => {
    e.preventDefault();
    const id = Number(userIdInput);
    if (!Number.isFinite(id) || id <= 0) {
      toast.error("Enter a valid User ID");
      return;
    }
    setVerifying(true);
    try {
      await otpApi.verify(id, otp.trim());
      setVerified(true);
      toast.success("Email verified successfully!");
      if (user) {
        await refreshUser();
      }
      setTimeout(() => router.push(user ? "/profile" : "/login"), 1200);
    } catch (err) {
      toast.error(extractErrorMessage(err, "Invalid or expired OTP"));
    } finally {
      setVerifying(false);
    }
  };

  return (
    <div className="paper-grid flex min-h-[calc(100vh-10rem)] items-center justify-center px-4 py-12">
      <Card className="looseleaf-margin w-full max-w-md pl-4">
        <CardHeader className="text-center pb-4">
          <div className="mx-auto mb-2 flex h-11 w-11 items-center justify-center rounded-md bg-sage text-white shadow-xs">
            <MailCheck className="h-5 w-5" />
          </div>
          <CardTitle className="text-2xl">Verify Your Email</CardTitle>
          <CardDescription>
            {emailHint
              ? `We can dispatch a 6-digit OTP to ${emailHint}.`
              : "Request and enter your 6-digit email verification code."}
          </CardDescription>
        </CardHeader>
        <CardContent className="space-y-5">
          {verified ? (
            <div className="rounded-md border border-sage/30 bg-sage/10 p-6 text-center">
              <CheckCircle2 className="mx-auto h-8 w-8 text-sage" />
              <p className="mt-2 font-serif text-lg font-semibold text-sage">
                Email Verified
              </p>
              <p className="mt-1 text-xs text-muted-foreground">
                Redirecting you shortly...
              </p>
            </div>
          ) : (
            <form onSubmit={handleVerify} className="space-y-4">
              <div className="space-y-1.5">
                <Label htmlFor="userId">User ID</Label>
                <div className="flex gap-2">
                  <Input
                    id="userId"
                    value={userIdInput}
                    onChange={(e) => setUserIdInput(e.target.value)}
                    placeholder="e.g. 1"
                    required
                  />
                  <Button
                    type="button"
                    variant="outline"
                    onClick={handleSendOtp}
                    disabled={sending}
                  >
                    {sending ? (
                      <Loader2 className="h-4 w-4 animate-spin" />
                    ) : (
                      <Send className="h-4 w-4" />
                    )}
                    Send OTP
                  </Button>
                </div>
              </div>

              <div className="space-y-1.5">
                <Label htmlFor="otp">6-Digit OTP</Label>
                <Input
                  id="otp"
                  value={otp}
                  onChange={(e) => setOtp(e.target.value.replace(/\D/g, "").slice(0, 6))}
                  placeholder="000000"
                  className="font-mono text-center text-lg tracking-[0.4em]"
                  maxLength={6}
                  required
                />
              </div>

              <Button type="submit" className="w-full" size="lg" disabled={verifying}>
                {verifying ? (
                  <>
                    <Loader2 className="h-4 w-4 animate-spin" />
                    Verifying...
                  </>
                ) : (
                  "Verify Email"
                )}
              </Button>
            </form>
          )}

          <p className="text-center text-sm text-muted-foreground">
            <Link href="/login" className="text-primary hover:underline">
              Return to sign in
            </Link>
          </p>
        </CardContent>
      </Card>
    </div>
  );
}

export default function VerifyOtpPage() {
  return (
    <Suspense
      fallback={
        <div className="py-16 text-center text-sm text-muted-foreground">
          Loading verification page...
        </div>
      }
    >
      <VerifyOtpContent />
    </Suspense>
  );
}
