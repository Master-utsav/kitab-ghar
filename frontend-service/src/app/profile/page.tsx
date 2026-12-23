"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";
import { useEffect, useState } from "react";
import {
  CheckCircle2,
  Loader2,
  MailWarning,
  Save,
  Shield,
  Trash2,
  User as UserIcon,
} from "lucide-react";
import { toast } from "sonner";
import { otpApi, userApi } from "@/lib/api";
import { useAuth } from "@/context/AuthContext";
import { Badge } from "@/components/ui/badge";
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
import { Separator } from "@/components/ui/separator";
import { extractErrorMessage, formatDate } from "@/lib/utils";

export default function ProfilePage() {
  const router = useRouter();
  const { user, loading, isAuthenticated, refreshUser, logout } = useAuth();

  const [userName, setUserName] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [saving, setSaving] = useState(false);
  const [sendingOtp, setSendingOtp] = useState(false);
  const [deleting, setDeleting] = useState(false);

  useEffect(() => {
    if (!loading && !isAuthenticated) {
      router.replace("/login");
    }
  }, [loading, isAuthenticated, router]);

  useEffect(() => {
    if (user) {
      setUserName(user.userName);
      setEmail(user.email);
    }
  }, [user]);

  if (loading || !user) {
    return (
      <div className="mx-auto max-w-3xl px-4 py-14">
        <div className="h-72 animate-pulse rounded-lg border border-border bg-secondary/70" />
      </div>
    );
  }

  const handleSave = async (e: React.FormEvent) => {
    e.preventDefault();
    setSaving(true);
    try {
      await userApi.update(user.userId, {
        userName: userName.trim(),
        email: email.trim(),
        password: password.trim() || undefined,
      });
      setPassword("");
      await refreshUser();
      toast.success("Profile updated successfully");
    } catch (err) {
      toast.error(extractErrorMessage(err, "Update failed"));
    } finally {
      setSaving(false);
    }
  };

  const handleSendOtp = async () => {
    setSendingOtp(true);
    try {
      await otpApi.send(user.userId);
      toast.success(`Verification OTP sent to ${user.email}`);
      router.push(
        `/verify-otp?userId=${user.userId}&email=${encodeURIComponent(user.email)}`
      );
    } catch (err) {
      toast.error(extractErrorMessage(err, "Failed to send OTP"));
    } finally {
      setSendingOtp(false);
    }
  };

  const handleDeleteAccount = async () => {
    if (!window.confirm("Are you sure you want to deactivate your account?")) {
      return;
    }
    setDeleting(true);
    try {
      await userApi.delete(user.userId);
      logout();
      toast.success("Your account has been deactivated");
      router.push("/");
    } catch (err) {
      toast.error(extractErrorMessage(err, "Could not delete account"));
    } finally {
      setDeleting(false);
    }
  };

  return (
    <div className="mx-auto max-w-3xl px-4 py-10 sm:px-6">
      <div className="border-b border-border pb-5">
        <p className="text-xs font-medium uppercase tracking-[0.18em] text-primary">
          Reader Card
        </p>
        <h1 className="mt-1 font-serif text-3xl font-bold">My Profile</h1>
      </div>

      {/* Summary Card */}
      <Card className="mt-6">
        <CardContent className="flex flex-col gap-4 p-6 sm:flex-row sm:items-center sm:justify-between">
          <div className="flex items-center gap-4">
            <span className="flex h-14 w-14 items-center justify-center rounded-full border border-primary/25 bg-secondary text-primary">
              <UserIcon className="h-7 w-7" />
            </span>
            <div>
              <div className="flex flex-wrap items-center gap-2">
                <h2 className="font-serif text-xl font-semibold">
                  {user.userName}
                </h2>
                <Badge variant={user.role === "ADMIN" ? "default" : "secondary"}>
                  <Shield className="h-3 w-3" />
                  {user.role}
                </Badge>
                <Badge variant="outline">{user.authProvider}</Badge>
              </div>
              <p className="text-sm text-muted-foreground">{user.email}</p>
              <p className="text-xs text-muted-foreground mt-0.5">
                Member since {formatDate(user.createdAt)} · ID #{user.userId}
              </p>
            </div>
          </div>

          <div className="flex items-center gap-2">
            {user.isEmailVerified ? (
              <Badge variant="sage" className="px-3 py-1">
                <CheckCircle2 className="h-3.5 w-3.5" />
                Email Verified
              </Badge>
            ) : (
              <Button
                variant="outline"
                size="sm"
                onClick={handleSendOtp}
                disabled={sendingOtp}
              >
                {sendingOtp ? (
                  <Loader2 className="h-4 w-4 animate-spin" />
                ) : (
                  <MailWarning className="h-4 w-4 text-amber" />
                )}
                Verify Email
              </Button>
            )}
          </div>
        </CardContent>
      </Card>

      {/* Edit Form */}
      <Card className="mt-6">
        <CardHeader>
          <CardTitle>Update Details</CardTitle>
          <CardDescription>
            Changing your email will mark it unverified until you confirm a new
            OTP.
          </CardDescription>
        </CardHeader>
        <CardContent>
          <form onSubmit={handleSave} className="space-y-4">
            <div className="grid gap-4 sm:grid-cols-2">
              <div className="space-y-1.5">
                <Label htmlFor="userName">Username</Label>
                <Input
                  id="userName"
                  value={userName}
                  onChange={(e) => setUserName(e.target.value)}
                  required
                />
              </div>
              <div className="space-y-1.5">
                <Label htmlFor="email">Email</Label>
                <Input
                  id="email"
                  type="email"
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  required
                />
              </div>
            </div>
            <div className="space-y-1.5">
              <Label htmlFor="password">New Password (optional)</Label>
              <Input
                id="password"
                type="password"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                placeholder="Leave blank to keep current password"
              />
            </div>
            <div className="flex flex-wrap items-center justify-between gap-3 pt-2">
              <Button type="submit" disabled={saving}>
                {saving ? (
                  <Loader2 className="h-4 w-4 animate-spin" />
                ) : (
                  <Save className="h-4 w-4" />
                )}
                Save Changes
              </Button>
              <Button variant="outline" asChild>
                <Link href="/payments">View My Orders</Link>
              </Button>
            </div>
          </form>

          <Separator className="my-6" />

          <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
            <div>
              <p className="text-sm font-medium text-destructive">
                Deactivate Account
              </p>
              <p className="text-xs text-muted-foreground">
                Soft-deletes your reader card on user-service.
              </p>
            </div>
            <Button
              variant="destructive"
              size="sm"
              onClick={handleDeleteAccount}
              disabled={deleting}
            >
              {deleting ? (
                <Loader2 className="h-4 w-4 animate-spin" />
              ) : (
                <Trash2 className="h-4 w-4" />
              )}
              Delete Account
            </Button>
          </div>
        </CardContent>
      </Card>
    </div>
  );
}
