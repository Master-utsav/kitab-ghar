"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";
import { useState } from "react";
import { Feather, Loader2 } from "lucide-react";
import { toast } from "sonner";
import { API_BASE_URL } from "@/lib/api";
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
import { Separator } from "@/components/ui/separator";
import { extractErrorMessage } from "@/lib/utils";

export default function SignupPage() {
  const router = useRouter();
  const { signup } = useAuth();
  const [userName, setUserName] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [submitting, setSubmitting] = useState(false);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setSubmitting(true);
    try {
      const user = await signup({ userName, email, password });
      toast.success("Account created! Please verify your email with OTP.");
      router.push(`/verify-otp?userId=${user.userId}&email=${encodeURIComponent(user.email)}`);
    } catch (err) {
      toast.error(extractErrorMessage(err, "Registration failed"));
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="paper-grid flex min-h-[calc(100vh-10rem)] items-center justify-center px-4 py-12">
      <Card className="looseleaf-margin w-full max-w-md pl-4">
        <CardHeader className="text-center pb-4">
          <div className="mx-auto mb-2 flex h-11 w-11 items-center justify-center rounded-md bg-primary text-primary-foreground shadow-xs">
            <Feather className="h-5 w-5" />
          </div>
          <CardTitle className="text-2xl">Join Kitab Ghar</CardTitle>
          <CardDescription>
            Create your free reader account. We&apos;ll send a welcome leaf to your inbox.
          </CardDescription>
        </CardHeader>
        <CardContent className="space-y-5">
          <form onSubmit={handleSubmit} className="space-y-4">
            <div className="space-y-1.5">
              <Label htmlFor="userName">Full Name / Username</Label>
              <Input
                id="userName"
                value={userName}
                onChange={(e) => setUserName(e.target.value)}
                placeholder="Aarav Sharma"
                minLength={2}
                required
              />
            </div>
            <div className="space-y-1.5">
              <Label htmlFor="email">Email Address</Label>
              <Input
                id="email"
                type="email"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                placeholder="aarav@example.com"
                required
              />
            </div>
            <div className="space-y-1.5">
              <Label htmlFor="password">Password</Label>
              <Input
                id="password"
                type="password"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                placeholder="Strong password (e.g. Reader@123)"
                minLength={8}
                required
              />
              <p className="text-[11px] text-muted-foreground">
                8–64 chars with uppercase, lowercase, digit, and special character
                (<span className="font-mono">@#$%^&amp;+=!</span>).
              </p>
            </div>
            <Button type="submit" className="w-full" size="lg" disabled={submitting}>
              {submitting ? (
                <>
                  <Loader2 className="h-4 w-4 animate-spin" />
                  Creating Account...
                </>
              ) : (
                "Create Reader Card"
              )}
            </Button>
          </form>

          <div className="relative">
            <Separator />
            <span className="absolute left-1/2 top-1/2 -translate-x-1/2 -translate-y-1/2 bg-card px-2 text-[11px] uppercase tracking-wider text-muted-foreground">
              Or sign up with
            </span>
          </div>

          <div className="grid grid-cols-2 gap-3">
            <Button variant="outline" asChild>
              <a href={`${API_BASE_URL}/oauth2/authorization/google`}>
                Google
              </a>
            </Button>
            <Button variant="outline" asChild>
              <a href={`${API_BASE_URL}/oauth2/authorization/github`}>
                GitHub
              </a>
            </Button>
          </div>

          <p className="text-center text-sm text-muted-foreground">
            Already registered?{" "}
            <Link
              href="/login"
              className="font-medium text-primary hover:underline"
            >
              Sign in
            </Link>
          </p>
        </CardContent>
      </Card>
    </div>
  );
}
